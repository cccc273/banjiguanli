package com.example.banjiguanli.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ClassStatsVO {

    private Long courseId;
    private String courseName;
    private BigDecimal credit;
    private Integer classSize;
    private Long submittedCount;
    private Long draftCount;
    private Long totalCount;
    private BigDecimal avgScore;
    private BigDecimal passRate;
    private BigDecimal maxScore;
    private BigDecimal minScore;
    private String recordStatus;
}
