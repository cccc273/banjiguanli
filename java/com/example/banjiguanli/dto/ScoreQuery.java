package com.example.banjiguanli.dto;

import lombok.Data;

@Data
public class ScoreQuery {

    private Long courseId;
    private Long termId;
    private String keyword;
    private String sort = "sno";
    private long page = 1;
    private long size = 20;
}
