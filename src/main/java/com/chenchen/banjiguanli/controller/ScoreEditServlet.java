package com.chenchen.banjiguanli.controller;

import com.chenchen.banjiguanli.entity.Score;
import com.chenchen.banjiguanli.entity.User;
import com.chenchen.banjiguanli.service.ScoreService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

/**
 * 成绩修改：GET 展示编辑表单，POST 保存并记录当前登录人作为修改人。
 */
@WebServlet("/score/edit")
public class ScoreEditServlet extends HttpServlet {

    private final ScoreService scoreService = new ScoreService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int id = Integer.parseInt(req.getParameter("id"));
        try {
            Score score = scoreService.findById(id);
            if (score == null) {
                resp.sendRedirect(req.getContextPath() + "/score/list");
                return;
            }
            req.setAttribute("score", score);
            req.getRequestDispatcher("/score_edit.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("查询成绩失败", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession();
        User loginUser = (User) session.getAttribute("loginUser");
        String modifier = loginUser != null ? loginUser.getRealName() : "unknown";
        int id = Integer.parseInt(req.getParameter("id"));
        try {
            BigDecimal score = new BigDecimal(req.getParameter("score"));
            scoreService.update(id, score, modifier);
            resp.sendRedirect(req.getContextPath() + "/score/list");
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            try {
                req.setAttribute("score", scoreService.findById(id));
            } catch (SQLException ex) {
                throw new ServletException("查询成绩失败", ex);
            }
            req.getRequestDispatcher("/score_edit.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException("成绩修改失败", e);
        }
    }
}
