package com.example.banjiguanli.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class StudentForm {

    @NotBlank(message = "学号不能为空")
    @Pattern(regexp = "^\\d{6,20}$", message = "学号必须为 6-20 位数字")
    private String sno;

    @NotBlank(message = "姓名不能为空")
    private String name;

    private String gender;

    @NotNull(message = "班级不能为空")
    private Long classId;

    @Pattern(regexp = "^$|^1\\d{10}$", message = "手机号格式不正确")
    private String phone;

    private String email;

    private Integer enrollYear = 2024;

    private Integer status = 1;
}
