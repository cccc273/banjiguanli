package com.example.banjiguanli.service;

import com.example.banjiguanli.vo.ClassStatsVO;
import com.example.banjiguanli.vo.CourseStatsVO;
import com.example.banjiguanli.vo.MyStatsVO;

import java.util.List;

public interface StatsService {

    CourseStatsVO courseStats(Long courseId);

    List<ClassStatsVO> classStats(Long termId);

    MyStatsVO myStats(Long termId);
}
