package com.example.banjiguanli.controller;

import com.example.banjiguanli.common.Constants;
import com.example.banjiguanli.common.RequireRole;
import com.example.banjiguanli.common.Result;
import com.example.banjiguanli.service.StatsService;
import com.example.banjiguanli.vo.ClassStatsVO;
import com.example.banjiguanli.vo.CourseStatsVO;
import com.example.banjiguanli.vo.MyStatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    @GetMapping("/course/{courseId}")
    @RequireRole(Constants.ROLE_TEACHER)
    public Result<CourseStatsVO> course(@PathVariable Long courseId) {
        return Result.ok(statsService.courseStats(courseId));
    }

    @GetMapping("/class")
    @RequireRole(Constants.ROLE_TEACHER)
    public Result<List<ClassStatsVO>> classStats(@RequestParam(required = false) Long termId) {
        return Result.ok(statsService.classStats(termId));
    }

    @GetMapping("/my")
    @RequireRole(Constants.ROLE_STUDENT)
    public Result<MyStatsVO> my(@RequestParam(required = false) Long termId) {
        return Result.ok(statsService.myStats(termId));
    }
}
