package com.example.banjiguanli.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CourseForm {

    @NotBlank(message = "课程代码不能为空")
    private String courseCode;

    @NotBlank(message = "课程名称不能为空")
    private String courseName;

    @NotNull(message = "学分不能为空")
    @DecimalMin(value = "0.5", message = "学分不能小于 0.5")
    private BigDecimal credit;

    @NotNull(message = "授课教师不能为空")
    private Long teacherId;

    @NotNull(message = "班级不能为空")
    private Long classId;

    @NotNull(message = "学期不能为空")
    private Long termId;

    @NotNull(message = "平时分权重不能为空")
    @DecimalMin(value = "0", message = "权重不能为负")
    @DecimalMax(value = "1", message = "权重不能大于 1")
    private BigDecimal usualWeight;

    @NotNull(message = "期末分权重不能为空")
    @DecimalMin(value = "0", message = "权重不能为负")
    @DecimalMax(value = "1", message = "权重不能大于 1")
    private BigDecimal examWeight;

    private Integer status = 1;
}
