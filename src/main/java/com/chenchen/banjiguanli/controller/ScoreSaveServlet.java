package com.chenchen.banjiguanli.controller;

import com.chenchen.banjiguanli.entity.Score;
import com.chenchen.banjiguanli.entity.Student;
import com.chenchen.banjiguanli.entity.User;
import com.chenchen.banjiguanli.service.ScoreService;
import com.chenchen.banjiguanli.service.StudentService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * 成绩录入：GET 展示录入表单（带学生下拉），POST 保存，并记录当前登录人作为录入人。
 */
@WebServlet("/score/add")
public class ScoreSaveServlet extends HttpServlet {

    private final ScoreService scoreService = new ScoreService();
    private final StudentService studentService = new StudentService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            List<Student> students = studentService.list();
            req.setAttribute("students", students);
            req.getRequestDispatcher("/score_form.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("查询学生列表失败", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession();
        User loginUser = (User) session.getAttribute("loginUser");

        Score sc = new Score();
        try {
            sc.setStudentId(Integer.valueOf(req.getParameter("studentId")));
            sc.setCourseName(req.getParameter("courseName"));
            sc.setScore(new BigDecimal(req.getParameter("score")));
            sc.setModifier(loginUser != null ? loginUser.getRealName() : "unknown");
            scoreService.add(sc);
            resp.sendRedirect(req.getContextPath() + "/score/list");
        } catch (NumberFormatException e) {
            showError(req, resp, "学生或分数格式不正确");
        } catch (IllegalArgumentException e) {
            showError(req, resp, e.getMessage());
        } catch (Exception e) {
            throw new ServletException("成绩录入失败", e);
        }
    }

    private void showError(HttpServletRequest req, HttpServletResponse resp, String msg)
            throws ServletException, IOException {
        try {
            List<Student> students = studentService.list();
            req.setAttribute("students", students);
            req.setAttribute("error", msg);
            req.getRequestDispatcher("/score_form.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("查询学生列表失败", e);
        }
    }
}
