package com.example.banjiguanli.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class ScoreBatchForm {

    @NotNull(message = "课程不能为空")
    private Long courseId;

    @NotEmpty(message = "没有需要保存的成绩")
    @Valid
    private List<ScoreRowForm> rows;
}
