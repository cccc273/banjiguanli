package com.example.banjiguanli.mapper;

import com.example.banjiguanli.vo.ClassStatsVO;
import com.example.banjiguanli.vo.CourseStatsVO;
import com.example.banjiguanli.vo.MyStatsVO;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

public interface StatsMapper {

    CourseStatsVO selectCourseStats(@Param("courseId") Long courseId);

    long selectDraftCount(@Param("courseId") Long courseId);

    List<BigDecimal> selectTotalsByCourse(@Param("courseId") Long courseId);

    List<ClassStatsVO> selectClassStats(@Param("termId") Long termId);

    MyStatsVO selectMyStats(@Param("studentId") Long studentId, @Param("termId") Long termId);

    Integer selectMyRank(@Param("studentId") Long studentId, @Param("termId") Long termId);
}
