package com.example.banjiguanli.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CourseStatsVO {

    private Long courseId;
    private String courseName;
    private BigDecimal credit;
    private Integer passScore;
    private Integer classSize;
    private Long totalCount;
    private Long draftCount;
    private BigDecimal avgScore;
    private BigDecimal passRate;
    private BigDecimal maxScore;
    private BigDecimal minScore;
    private List<SegmentVO> segments;
}
