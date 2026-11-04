package com.example.banjiguanli.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.banjiguanli.common.BizException;
import com.example.banjiguanli.common.Constants;
import com.example.banjiguanli.common.ErrorCode;
import com.example.banjiguanli.common.LoginUser;
import com.example.banjiguanli.dto.LoginRequest;
import com.example.banjiguanli.entity.SysUser;
import com.example.banjiguanli.mapper.SysUserMapper;
import com.example.banjiguanli.service.AuthService;
import com.example.banjiguanli.vo.LoginVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final HttpServletRequest request;

    @Override
    public LoginVO login(LoginRequest req) {
        SysUser user = userMapper.selectOne(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getUsername, req.getUsername().trim()));
        if (user == null || !passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException(ErrorCode.FORBIDDEN, "账号已被停用");
        }
        LocalDateTime now = LocalDateTime.now();
        user.setLastLoginAt(now);
        user.setUpdatedAt(now);
        userMapper.updateById(user);

        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), user.getRealName(),
                user.getRole(), user.getStudentId());
        request.getSession(true).setAttribute(Constants.SESSION_USER, loginUser);

        LoginVO vo = new LoginVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRole(user.getRole());
        vo.setStudentId(user.getStudentId());
        vo.setRedirect(Constants.ROLE_TEACHER.equals(user.getRole()) ? "/teacher/dashboard" : "/student/scores");
        return vo;
    }

    @Override
    public void logout() {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }
}
