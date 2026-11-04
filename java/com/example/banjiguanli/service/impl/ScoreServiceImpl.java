package com.example.banjiguanli.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.banjiguanli.common.BizException;
import com.example.banjiguanli.common.Constants;
import com.example.banjiguanli.common.ErrorCode;
import com.example.banjiguanli.common.LoginUser;
import com.example.banjiguanli.common.LoginUserHolder;
import com.example.banjiguanli.common.PageResult;
import com.example.banjiguanli.dto.ScoreBatchForm;
import com.example.banjiguanli.dto.ScoreQuery;
import com.example.banjiguanli.dto.ScoreRowForm;
import com.example.banjiguanli.entity.Course;
import com.example.banjiguanli.entity.Score;
import com.example.banjiguanli.entity.ScoreLog;
import com.example.banjiguanli.entity.Student;
import com.example.banjiguanli.mapper.CourseMapper;
import com.example.banjiguanli.mapper.ScoreLogMapper;
import com.example.banjiguanli.mapper.ScoreMapper;
import com.example.banjiguanli.mapper.StudentMapper;
import com.example.banjiguanli.service.ScoreService;
import com.example.banjiguanli.util.ScoreCalculator;
import com.example.banjiguanli.vo.EntryRowVO;
import com.example.banjiguanli.vo.ScoreRowVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScoreServiceImpl implements ScoreService {

    private final ScoreMapper scoreMapper;
    private final CourseMapper courseMapper;
    private final StudentMapper studentMapper;
    private final ScoreLogMapper scoreLogMapper;

    @Override
    public PageResult<ScoreRowVO> page(ScoreQuery query) {
        Page<ScoreRowVO> page = new Page<>(query.getPage(), query.getSize());
        IPage<ScoreRowVO> result = scoreMapper.selectScorePage(page, query);
        return PageResult.of(result);
    }

    @Override
    public List<EntryRowVO> entryRows(Long courseId) {
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "课程不存在");
        }
        return scoreMapper.selectEntryRows(courseId, course.getClassId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveBatch(ScoreBatchForm form) {
        Course course = courseMapper.selectById(form.getCourseId());
        if (course == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "课程不存在");
        }
        long submitted = scoreMapper.countByCourseAndStatus(course.getId(), Constants.STATUS_SUBMITTED);
        if (submitted > 0) {
            throw new BizException(ErrorCode.CONFLICT, "该课程成绩已提交，请先解锁后再修改");
        }
        List<Student> students = studentMapper.selectList(Wrappers.<Student>lambdaQuery()
                .eq(Student::getClassId, course.getClassId()));
        Set<Long> classStudentIds = students.stream().map(Student::getId).collect(Collectors.toSet());
        LoginUser operator = LoginUserHolder.get();
        LocalDateTime now = LocalDateTime.now();

        for (ScoreRowForm row : form.getRows()) {
            if (!classStudentIds.contains(row.getStudentId())) {
                throw new BizException("学生不属于该班级：" + row.getStudentId());
            }
            BigDecimal total = ScoreCalculator.calcTotal(row.getUsualScore(), row.getExamScore(),
                    course.getUsualWeight(), course.getExamWeight());
            int pass = ScoreCalculator.isPass(total, course.getPassScore()) ? 1 : 0;

            Score existing = scoreMapper.selectOne(Wrappers.<Score>lambdaQuery()
                    .eq(Score::getStudentId, row.getStudentId())
                    .eq(Score::getCourseId, course.getId()));
            if (existing == null) {
                Score score = new Score();
                score.setStudentId(row.getStudentId());
                score.setCourseId(course.getId());
                score.setUsualScore(row.getUsualScore());
                score.setExamScore(row.getExamScore());
                score.setTotalScore(total);
                score.setIsPass(pass);
                score.setStatus(Constants.STATUS_DRAFT);
                score.setRemark(row.getRemark());
                score.setCreatedBy(operator == null ? null : operator.getId());
                score.setCreatedAt(now);
                score.setUpdatedAt(now);
                scoreMapper.insert(score);
                writeLog(score, "CREATE", null, total, operator);
            } else {
                BigDecimal oldTotal = existing.getTotalScore();
                existing.setUsualScore(row.getUsualScore());
                existing.setExamScore(row.getExamScore());
                existing.setTotalScore(total);
                existing.setIsPass(pass);
                existing.setRemark(row.getRemark());
                existing.setUpdatedBy(operator == null ? null : operator.getId());
                existing.setUpdatedAt(now);
                scoreMapper.updateById(existing);
                writeLog(existing, "UPDATE", oldTotal, total, operator);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submit(Long courseId) {
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "课程不存在");
        }
        long total = scoreMapper.countByCourse(courseId);
        if (total == 0) {
            throw new BizException("该课程尚未录入成绩，无法提交");
        }
        if (scoreMapper.countByCourseAndStatus(courseId, Constants.STATUS_SUBMITTED) == total) {
            throw new BizException(ErrorCode.CONFLICT, "该课程成绩已提交，请勿重复操作");
        }
        LoginUser operator = LoginUserHolder.get();
        scoreMapper.updateStatusByCourse(courseId, Constants.STATUS_SUBMITTED,
                operator == null ? null : operator.getId(), LocalDateTime.now());
        writeCourseLog(courseId, "SUBMIT", operator);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlock(Long courseId) {
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "课程不存在");
        }
        if (scoreMapper.countByCourseAndStatus(courseId, Constants.STATUS_SUBMITTED) == 0) {
            throw new BizException(ErrorCode.CONFLICT, "该课程尚未提交，无需解锁");
        }
        LoginUser operator = LoginUserHolder.get();
        scoreMapper.updateStatusByCourse(courseId, Constants.STATUS_DRAFT,
                operator == null ? null : operator.getId(), LocalDateTime.now());
        writeCourseLog(courseId, "UNLOCK", operator);
    }

    @Override
    public List<ScoreRowVO> myScores(Long termId) {
        LoginUser user = LoginUserHolder.get();
        if (user == null || user.getStudentId() == null) {
            throw new BizException(ErrorCode.FORBIDDEN, "仅学生账号可查询本人成绩");
        }
        return scoreMapper.selectMyScores(user.getStudentId(), termId);
    }

    private void writeLog(Score score, String action, BigDecimal oldTotal, BigDecimal newTotal, LoginUser operator) {
        ScoreLog log = new ScoreLog();
        log.setScoreId(score.getId());
        log.setCourseId(score.getCourseId());
        log.setStudentId(score.getStudentId());
        log.setAction(action);
        log.setOldTotal(oldTotal);
        log.setNewTotal(newTotal);
        log.setOperatorId(operator == null ? null : operator.getId());
        log.setOperatorName(operator == null ? null : operator.getRealName());
        log.setCreatedAt(LocalDateTime.now());
        scoreLogMapper.insert(log);
    }

    private void writeCourseLog(Long courseId, String action, LoginUser operator) {
        ScoreLog log = new ScoreLog();
        log.setCourseId(courseId);
        log.setAction(action);
        log.setOperatorId(operator == null ? null : operator.getId());
        log.setOperatorName(operator == null ? null : operator.getRealName());
        log.setCreatedAt(LocalDateTime.now());
        scoreLogMapper.insert(log);
    }
}
