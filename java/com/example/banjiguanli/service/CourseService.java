package com.example.banjiguanli.service;

import com.example.banjiguanli.dto.CourseForm;
import com.example.banjiguanli.entity.Course;

import java.util.List;

public interface CourseService {

    List<Course> list(Long termId);

    Course getById(Long id);

    Long create(CourseForm form);

    void update(Long id, CourseForm form);

    void delete(Long id);
}
