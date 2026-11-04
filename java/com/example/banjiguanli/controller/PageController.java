package com.example.banjiguanli.controller;

import com.example.banjiguanli.common.Constants;
import com.example.banjiguanli.common.LoginUser;
import com.example.banjiguanli.common.LoginUserHolder;
import com.example.banjiguanli.common.RequireRole;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/login")
    public String login(HttpSession session) {
        return session.getAttribute(Constants.SESSION_USER) == null ? "login" : "redirect:/";
    }

    @GetMapping("/")
    public String index() {
        LoginUser user = LoginUserHolder.get();
        if (user == null) {
            return "redirect:/login";
        }
        return Constants.ROLE_TEACHER.equals(user.getRole())
                ? "redirect:/teacher/dashboard"
                : "redirect:/student/scores";
    }

    @GetMapping("/teacher/dashboard")
    @RequireRole(Constants.ROLE_TEACHER)
    public String dashboard() {
        return "teacher/dashboard";
    }

    @GetMapping("/teacher/scores")
    @RequireRole(Constants.ROLE_TEACHER)
    public String scores() {
        return "teacher/scores";
    }

    @GetMapping("/teacher/scores/entry")
    @RequireRole(Constants.ROLE_TEACHER)
    public String entry() {
        return "teacher/entry";
    }

    @GetMapping("/teacher/stats")
    @RequireRole(Constants.ROLE_TEACHER)
    public String stats() {
        return "teacher/stats";
    }

    @GetMapping("/teacher/students")
    @RequireRole(Constants.ROLE_TEACHER)
    public String students() {
        return "teacher/students";
    }

    @GetMapping("/teacher/courses")
    @RequireRole(Constants.ROLE_TEACHER)
    public String courses() {
        return "teacher/courses";
    }

    @GetMapping("/student/scores")
    @RequireRole(Constants.ROLE_STUDENT)
    public String myScores() {
        return "student/scores";
    }
}
