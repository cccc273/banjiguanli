package com.example.banjiguanli.service;

import com.example.banjiguanli.common.PageResult;
import com.example.banjiguanli.dto.ScoreBatchForm;
import com.example.banjiguanli.dto.ScoreQuery;
import com.example.banjiguanli.vo.EntryRowVO;
import com.example.banjiguanli.vo.ScoreRowVO;

import java.util.List;

public interface ScoreService {

    PageResult<ScoreRowVO> page(ScoreQuery query);

    List<EntryRowVO> entryRows(Long courseId);

    void saveBatch(ScoreBatchForm form);

    void submit(Long courseId);

    void unlock(Long courseId);

    List<ScoreRowVO> myScores(Long termId);
}
