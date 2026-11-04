package com.example.banjiguanli.controller;

import com.example.banjiguanli.common.Constants;
import com.example.banjiguanli.common.PageResult;
import com.example.banjiguanli.common.RequireRole;
import com.example.banjiguanli.common.Result;
import com.example.banjiguanli.dto.StudentForm;
import com.example.banjiguanli.entity.Student;
import com.example.banjiguanli.service.StudentService;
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

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
@RequireRole(Constants.ROLE_TEACHER)
public class StudentController {

    private final StudentService studentService;

    @GetMapping
    public Result<PageResult<Student>> page(@RequestParam(required = false) String keyword,
                                            @RequestParam(defaultValue = "1") long page,
                                            @RequestParam(defaultValue = "20") long size) {
        return Result.ok(studentService.page(keyword, page, size));
    }

    @PostMapping
    public Result<Long> create(@RequestBody @Valid StudentForm form) {
        return Result.ok("新增成功", studentService.create(form));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody @Valid StudentForm form) {
        studentService.update(id, form);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        studentService.delete(id);
        return Result.ok();
    }
}
