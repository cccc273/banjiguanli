package com.example.banjiguanli.service;

import com.example.banjiguanli.dto.LoginRequest;
import com.example.banjiguanli.vo.LoginVO;

public interface AuthService {

    LoginVO login(LoginRequest request);

    void logout();
}
