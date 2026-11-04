package com.example.banjiguanli.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class EntryRowVO {

    private Long studentId;
    private String sno;
    private String studentName;
    private Long scoreId;
    private BigDecimal usualScore;
    private BigDecimal examScore;
    private BigDecimal totalScore;
    private Integer isPass;
    private String status;
    private String remark;
}
