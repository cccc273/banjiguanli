package com.example.banjiguanli.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.banjiguanli.common.BizException;
import com.example.banjiguanli.common.ErrorCode;
import com.example.banjiguanli.common.LoginUser;
import com.example.banjiguanli.common.LoginUserHolder;
import com.example.banjiguanli.entity.Course;
import com.example.banjiguanli.entity.Student;
import com.example.banjiguanli.entity.Term;
import com.example.banjiguanli.mapper.CourseMapper;
import com.example.banjiguanli.mapper.StatsMapper;
import com.example.banjiguanli.mapper.StudentMapper;
import com.example.banjiguanli.service.MetaService;
import com.example.banjiguanli.service.StatsService;
import com.example.banjiguanli.vo.ClassStatsVO;
import com.example.banjiguanli.vo.CourseStatsVO;
import com.example.banjiguanli.vo.MyStatsVO;
import com.example.banjiguanli.vo.SegmentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private final StatsMapper statsMapper;
    private final CourseMapper courseMapper;
    private final StudentMapper studentMapper;
    private final MetaService metaService;

    @Override
    public CourseStatsVO courseStats(Long courseId) {
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "课程不存在");
        }
        CourseStatsVO vo = statsMapper.selectCourseStats(courseId);
        if (vo == null) {
            vo = new CourseStatsVO();
        }
        vo.setCourseId(course.getId());
        vo.setCourseName(course.getCourseName());
        vo.setCredit(course.getCredit());
        vo.setPassScore(course.getPassScore());
        vo.setClassSize(classSize(course.getClassId()));
        vo.setDraftCount(statsMapper.selectDraftCount(courseId));
        vo.setSegments(buildSegments(statsMapper.selectTotalsByCourse(courseId)));
        return vo;
    }

    @Override
    public List<ClassStatsVO> classStats(Long termId) {
        Long effectiveTermId = termId;
        if (effectiveTermId == null) {
            Term current = metaService.currentTerm();
            effectiveTermId = current == null ? null : current.getId();
        }
        List<ClassStatsVO> list = statsMapper.selectClassStats(effectiveTermId);
        for (ClassStatsVO item : list) {
            Course course = courseMapper.selectById(item.getCourseId());
            if (course != null) {
                item.setClassSize(classSize(course.getClassId()));
            } else {
                item.setClassSize(0);
            }
        }
        return list;
    }

    @Override
    public MyStatsVO myStats(Long termId) {
        LoginUser user = LoginUserHolder.get();
        if (user == null || user.getStudentId() == null) {
            throw new BizException(ErrorCode.FORBIDDEN, "仅学生账号可查看个人统计");
        }
        Student student = studentMapper.selectById(user.getStudentId());
        if (student == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "学生信息不存在");
        }
        Long effectiveTermId = termId;
        if (effectiveTermId == null) {
            Term current = metaService.currentTerm();
            effectiveTermId = current == null ? null : current.getId();
        }
        MyStatsVO vo = statsMapper.selectMyStats(student.getId(), effectiveTermId);
        if (vo == null) {
            vo = new MyStatsVO();
        }
        vo.setStudentName(student.getName());
        vo.setSno(student.getSno());
        vo.setRank(statsMapper.selectMyRank(student.getId(), effectiveTermId));
        vo.setClassSize(classSize(student.getClassId()));
        return vo;
    }

    private int classSize(Long classId) {
        if (classId == null) {
            return 0;
        }
        Long count = studentMapper.selectCount(Wrappers.<Student>lambdaQuery()
                .eq(Student::getClassId, classId)
                .eq(Student::getStatus, 1));
        return count == null ? 0 : count.intValue();
    }

    private List<SegmentVO> buildSegments(List<BigDecimal> totals) {
        long belowSixty = 0;
        long sixties = 0;
        long seventies = 0;
        long eighties = 0;
        long nineties = 0;
        for (BigDecimal total : totals) {
            double value = total.doubleValue();
            if (value < 60) {
                belowSixty++;
            } else if (value < 70) {
                sixties++;
            } else if (value < 80) {
                seventies++;
            } else if (value < 90) {
                eighties++;
            } else {
                nineties++;
            }
        }
        List<SegmentVO> segments = new ArrayList<>();
        segments.add(new SegmentVO("60以下", belowSixty));
        segments.add(new SegmentVO("60-69", sixties));
        segments.add(new SegmentVO("70-79", seventies));
        segments.add(new SegmentVO("80-89", eighties));
        segments.add(new SegmentVO("90-100", nineties));
        return segments;
    }
}
