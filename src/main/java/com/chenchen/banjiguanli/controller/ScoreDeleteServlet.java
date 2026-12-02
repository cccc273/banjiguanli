package com.chenchen.banjiguanli.controller;

import com.chenchen.banjiguanli.entity.User;
import com.chenchen.banjiguanli.service.ScoreService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 成绩删除：POST 删除，记录当前操作人。
 */
@WebServlet("/score/delete")
public class ScoreDeleteServlet extends HttpServlet {

    private final ScoreService scoreService = new ScoreService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession();
        User loginUser = (User) session.getAttribute("loginUser");
        int id = Integer.parseInt(req.getParameter("id"));
        try {
            scoreService.delete(id);
        } catch (Exception e) {
            throw new ServletException("删除成绩失败", e);
        }
        resp.sendRedirect(req.getContextPath() + "/score/list");
    }
}
