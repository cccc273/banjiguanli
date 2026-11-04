package com.example.banjiguanli.controller;

import com.example.banjiguanli.common.Constants;
import com.example.banjiguanli.common.RequireRole;
import com.example.banjiguanli.common.Result;
import com.example.banjiguanli.dto.CourseForm;
import com.example.banjiguanli.entity.Course;
import com.example.banjiguanli.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
@RequireRole(Constants.ROLE_TEACHER)
public class CourseController {

    private final CourseService courseService;

    @GetMapping
    public Result<List<Course>> list(@RequestParam(required = false) Long termId) {
        return Result.ok(courseService.list(termId));
    }

    @GetMapping("/{id}")
    public Result<Course> detail(@PathVariable Long id) {
        return Result.ok(courseService.getById(id));
    }

    @PostMapping
    public Result<Long> create(@RequestBody @Valid CourseForm form) {
        return Result.ok("新增成功", courseService.create(form));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody @Valid CourseForm form) {
        courseService.update(id, form);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        courseService.delete(id);
        return Result.ok();
    }
}
