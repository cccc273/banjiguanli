package com.example.banjiguanli.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.banjiguanli.common.BizException;
import com.example.banjiguanli.common.ErrorCode;
import com.example.banjiguanli.dto.CourseForm;
import com.example.banjiguanli.entity.Course;
import com.example.banjiguanli.entity.Score;
import com.example.banjiguanli.mapper.CourseMapper;
import com.example.banjiguanli.mapper.ScoreMapper;
import com.example.banjiguanli.service.CourseService;
import com.example.banjiguanli.util.ScoreCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseMapper courseMapper;
    private final ScoreMapper scoreMapper;

    @Override
    public List<Course> list(Long termId) {
        return courseMapper.selectList(Wrappers.<Course>lambdaQuery()
                .eq(termId != null, Course::getTermId, termId)
                .orderByAsc(Course::getCourseCode));
    }

    @Override
    public Course getById(Long id) {
        Course course = courseMapper.selectById(id);
        if (course == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "课程不存在");
        }
        return course;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(CourseForm form) {
        checkWeight(form);
        Long exists = courseMapper.selectCount(Wrappers.<Course>lambdaQuery()
                .eq(Course::getCourseCode, form.getCourseCode())
                .eq(Course::getClassId, form.getClassId())
                .eq(Course::getTermId, form.getTermId()));
        if (exists != null && exists > 0) {
            throw new BizException(ErrorCode.CONFLICT, "该学期已存在课程代码：" + form.getCourseCode());
        }
        LocalDateTime now = LocalDateTime.now();
        Course course = new Course();
        fill(course, form);
        course.setFullScore(100);
        course.setPassScore(60);
        course.setCreatedAt(now);
        course.setUpdatedAt(now);
        courseMapper.insert(course);
        return course.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, CourseForm form) {
        checkWeight(form);
        Course course = getById(id);
        Long used = scoreMapper.selectCount(Wrappers.<Score>lambdaQuery().eq(Score::getCourseId, id));
        boolean weightChanged = course.getUsualWeight().compareTo(form.getUsualWeight()) != 0
                || course.getExamWeight().compareTo(form.getExamWeight()) != 0;
        if (used != null && used > 0 && weightChanged) {
            throw new BizException(ErrorCode.CONFLICT, "该课程已有成绩，不能修改权重");
        }
        fill(course, form);
        course.setUpdatedAt(LocalDateTime.now());
        courseMapper.updateById(course);

        if (used != null && used > 0) {
            List<Score> scores = scoreMapper.selectList(Wrappers.<Score>lambdaQuery().eq(Score::getCourseId, id));
            for (Score score : scores) {
                BigDecimal total = ScoreCalculator.calcTotal(score.getUsualScore(), score.getExamScore(),
                        course.getUsualWeight(), course.getExamWeight());
                score.setTotalScore(total);
                score.setIsPass(ScoreCalculator.isPass(total, course.getPassScore()) ? 1 : 0);
                score.setUpdatedAt(LocalDateTime.now());
                scoreMapper.updateById(score);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        getById(id);
        Long used = scoreMapper.selectCount(Wrappers.<Score>lambdaQuery().eq(Score::getCourseId, id));
        if (used != null && used > 0) {
            throw new BizException(ErrorCode.CONFLICT, "该课程已有成绩记录，不能删除");
        }
        courseMapper.deleteById(id);
    }

    private void fill(Course course, CourseForm form) {
        course.setCourseCode(form.getCourseCode());
        course.setCourseName(form.getCourseName());
        course.setCredit(form.getCredit());
        course.setTeacherId(form.getTeacherId());
        course.setClassId(form.getClassId());
        course.setTermId(form.getTermId());
        course.setUsualWeight(form.getUsualWeight());
        course.setExamWeight(form.getExamWeight());
        course.setStatus(form.getStatus() == null ? 1 : form.getStatus());
    }

    private void checkWeight(CourseForm form) {
        BigDecimal sum = form.getUsualWeight().add(form.getExamWeight());
        if (sum.compareTo(BigDecimal.ONE) != 0) {
            throw new BizException("平时分权重 + 期末分权重必须等于 1.00，当前为 " + sum.toPlainString());
        }
    }
}
