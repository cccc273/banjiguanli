package com.chenchen.banjiguanli.service;

import com.chenchen.banjiguanli.dao.ScoreDao;
import com.chenchen.banjiguanli.entity.Score;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * 成绩业务层：包含业务规则，例如分数必须在 0~100、同一学生同一门课程不能重复录入。
 */
public class ScoreService {

    private final ScoreDao scoreDao = new ScoreDao();

    public List<Score> list() throws SQLException {
        return scoreDao.findAll();
    }

    public Score findById(int id) throws SQLException {
        return scoreDao.findById(id);
    }

    public void add(Score sc) throws SQLException {
        if (sc.getCourseName() == null || sc.getCourseName().trim().isEmpty()) {
            throw new IllegalArgumentException("课程名称不能为空");
        }
        validateScore(sc.getScore());
        String courseName = sc.getCourseName().trim();
        if (scoreDao.existsByStudentAndCourse(sc.getStudentId(), courseName)) {
            throw new IllegalArgumentException("该学生此门课程的成绩已录入，不能重复");
        }
        sc.setCourseName(courseName);
        scoreDao.insert(sc);
    }

    public void update(int id, BigDecimal score, String modifier) throws SQLException {
        validateScore(score);
        if (modifier == null || modifier.trim().isEmpty()) {
            throw new IllegalArgumentException("修改人不能为空");
        }
        scoreDao.updateScore(id, score, modifier);
    }

    public void delete(int id) throws SQLException {
        scoreDao.deleteById(id);
    }

    public int countByStudentId(int studentId) throws SQLException {
        return scoreDao.countByStudentId(studentId);
    }

    private void validateScore(BigDecimal score) {
        if (score == null) {
            throw new IllegalArgumentException("分数不能为空");
        }
        if (score.compareTo(BigDecimal.ZERO) < 0 || score.compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException("分数必须在 0 到 100 之间");
        }
    }
}
