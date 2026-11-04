package com.example.banjiguanli.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ScoreRowForm {

    @NotNull(message = "学生不能为空")
    private Long studentId;

    @NotNull(message = "平时分不能为空")
    @DecimalMin(value = "0", message = "平时分必须在 0~100 之间")
    @DecimalMax(value = "100", message = "平时分必须在 0~100 之间")
    private BigDecimal usualScore;

    @NotNull(message = "期末分不能为空")
    @DecimalMin(value = "0", message = "期末分必须在 0~100 之间")
    @DecimalMax(value = "100", message = "期末分必须在 0~100 之间")
    private BigDecimal examScore;

    private String remark;
}
