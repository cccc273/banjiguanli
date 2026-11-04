package com.example.banjiguanli.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("tb_score_log")
public class ScoreLog {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long scoreId;
    private Long courseId;
    private Long studentId;
    private String action;
    private BigDecimal oldTotal;
    private BigDecimal newTotal;
    private Long operatorId;
    private String operatorName;
    private LocalDateTime createdAt;
}
