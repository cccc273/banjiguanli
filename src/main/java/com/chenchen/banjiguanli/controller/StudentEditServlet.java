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

/**
 * 学生编辑：GET 展示编辑表单，POST 保存修改。
 */
@WebServlet("/student/edit")
public class StudentEditServlet extends HttpServlet {

    private final StudentService studentService = new StudentService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int id = Integer.parseInt(req.getParameter("id"));
        try {
            Student student = studentService.findById(id);
            if (student == null) {
                resp.sendRedirect(req.getContextPath() + "/student/list");
                return;
            }
            req.setAttribute("student", student);
            req.setAttribute("editMode", true);
            req.getRequestDispatcher("/student_form.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("查询学生失败", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int id = Integer.parseInt(req.getParameter("id"));
        Student s = new Student();
        s.setId(id);
        s.setStudentNo(req.getParameter("studentNo"));
        s.setName(req.getParameter("name"));
        s.setClassName(req.getParameter("className"));
        try {
            studentService.update(s);
            resp.sendRedirect(req.getContextPath() + "/student/list");
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("student", s);
            req.setAttribute("editMode", true);
            req.getRequestDispatcher("/student_form.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException("修改学生失败", e);
        }
    }
}
