package com.example.banjiguanli.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ScoreRowVO {

    private Long id;
    private Long studentId;
    private String sno;
    private String studentName;
    private Long courseId;
    private String courseName;
    private Long termId;
    private String termName;
    private BigDecimal usualScore;
    private BigDecimal examScore;
    private BigDecimal totalScore;
    private Integer isPass;
    private String status;
    private String remark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime updatedAt;
}
