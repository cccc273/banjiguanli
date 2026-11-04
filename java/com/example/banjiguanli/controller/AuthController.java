package com.example.banjiguanli.controller;

import com.example.banjiguanli.common.LoginUser;
import com.example.banjiguanli.common.LoginUserHolder;
import com.example.banjiguanli.common.Result;
import com.example.banjiguanli.dto.LoginRequest;
import com.example.banjiguanli.service.AuthService;
import com.example.banjiguanli.vo.LoginVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody @Valid LoginRequest request) {
        return Result.ok("登录成功", authService.login(request));
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout();
        return Result.ok();
    }

    @GetMapping("/me")
    public Result<LoginUser> me() {
        return Result.ok(LoginUserHolder.get());
    }
}
