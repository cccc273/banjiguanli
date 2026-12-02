package com.chenchen.banjiguanli.controller;

import com.chenchen.banjiguanli.entity.Student;
import com.chenchen.banjiguanli.service.StudentService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * 学生列表：查询全部学生并转发到 JSP 展示。
 */
@WebServlet("/student/list")
public class StudentListServlet extends HttpServlet {

    private final StudentService studentService = new StudentService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            List<Student> students = studentService.list();
            req.setAttribute("students", students);
            req.getRequestDispatcher("/student_list.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("查询学生列表失败", e);
        }
    }
}
