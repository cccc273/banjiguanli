package com.chenchen.banjiguanli.controller;

import com.chenchen.banjiguanli.util.DBUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;

/**
 * 健康检查：部署后先用这个地址确认应用与数据库都通了，再走业务页面。
 * 返回 200 表示正常，503 表示数据库连不上。
 */
@WebServlet("/health")
public class HealthServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        out.println("app=UP");

        try (Connection conn = DBUtil.getConnection()) {
            if (conn.isValid(3)) {
                out.println("db=UP");
            } else {
                out.println("db=INVALID");
            }
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            out.println("db=DOWN");
            out.println("reason=" + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
        out.flush();
    }
}
