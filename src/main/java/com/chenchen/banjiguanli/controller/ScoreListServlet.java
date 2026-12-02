package com.chenchen.banjiguanli.controller;

import com.chenchen.banjiguanli.entity.Score;
import com.chenchen.banjiguanli.entity.Student;
import com.chenchen.banjiguanli.service.ScoreService;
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
 * 成绩列表：查询全部成绩（联表带出学生姓名/学号），同时准备学生下拉数据。
 */
@WebServlet("/score/list")
public class ScoreListServlet extends HttpServlet {

    private final ScoreService scoreService = new ScoreService();
    private final StudentService studentService = new StudentService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            List<Score> scores = scoreService.list();
            List<Student> students = studentService.list();
            req.setAttribute("scores", scores);
            req.setAttribute("students", students);
            req.getRequestDispatcher("/score_list.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("查询成绩列表失败", e);
        }
    }
}
