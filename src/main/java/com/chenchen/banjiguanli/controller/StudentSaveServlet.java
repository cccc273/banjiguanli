package com.chenchen.banjiguanli.controller;

import com.chenchen.banjiguanli.entity.Student;
import com.chenchen.banjiguanli.service.StudentService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 学生新增：GET 展示表单，POST 处理保存。
 */
@WebServlet("/student/add")
public class StudentSaveServlet extends HttpServlet {

    private final StudentService studentService = new StudentService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/student_form.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Student s = new Student();
        s.setStudentNo(req.getParameter("studentNo"));
        s.setName(req.getParameter("name"));
        s.setClassName(req.getParameter("className"));
        try {
            studentService.add(s);
            resp.sendRedirect(req.getContextPath() + "/student/list");
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("student", s);
            req.getRequestDispatcher("/student_form.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException("新增学生失败", e);
        }
    }
}
