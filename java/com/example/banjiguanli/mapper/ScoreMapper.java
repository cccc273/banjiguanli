package com.example.banjiguanli.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.banjiguanli.dto.ScoreQuery;
import com.example.banjiguanli.entity.Score;
import com.example.banjiguanli.vo.EntryRowVO;
import com.example.banjiguanli.vo.ScoreRowVO;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ScoreMapper extends BaseMapper<Score> {

    IPage<ScoreRowVO> selectScorePage(IPage<ScoreRowVO> page, @Param("q") ScoreQuery query);

    List<ScoreRowVO> selectMyScores(@Param("studentId") Long studentId, @Param("termId") Long termId);

    List<EntryRowVO> selectEntryRows(@Param("courseId") Long courseId, @Param("classId") Long classId);

    int updateStatusByCourse(@Param("courseId") Long courseId, @Param("status") String status,
                             @Param("updatedBy") Long updatedBy, @Param("updatedAt") LocalDateTime updatedAt);

    long countByCourseAndStatus(@Param("courseId") Long courseId, @Param("status") String status);

    long countByCourse(@Param("courseId") Long courseId);
}
