package com.example.banjiguanli.service;

import com.example.banjiguanli.common.PageResult;
import com.example.banjiguanli.dto.StudentForm;
import com.example.banjiguanli.entity.Student;

public interface StudentService {

    PageResult<Student> page(String keyword, long page, long size);

    Long create(StudentForm form);

    void update(Long id, StudentForm form);

    void delete(Long id);
}
