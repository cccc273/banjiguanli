package com.example.banjiguanli.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

@Data
@TableName("tb_term")
public class Term {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String termCode;
    private String termName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer isCurrent;
}
