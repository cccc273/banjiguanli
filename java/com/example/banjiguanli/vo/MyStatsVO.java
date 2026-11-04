package com.example.banjiguanli.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class MyStatsVO {

    private String studentName;
    private String sno;
    private BigDecimal avgScore;
    private Long passCount;
    private Long totalCount;
    private Integer rank;
    private Integer classSize;
}
