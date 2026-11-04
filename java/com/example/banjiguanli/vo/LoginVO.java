package com.example.banjiguanli.vo;

import lombok.Data;

@Data
public class LoginVO {

    private Long id;
    private String username;
    private String realName;
    private String role;
    private Long studentId;
    private String redirect;
}
