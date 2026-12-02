package com.chenchen.banjiguanli.dao;

import com.chenchen.banjiguanli.entity.Score;
import com.chenchen.banjiguanli.util.DBUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 成绩表的数据访问对象。
 */
public class ScoreDao {

    public List<Score> findAll() throws SQLException {
        String sql = "SELECT s.id, s.student_id, st.student_no, st.name AS student_name, " +
                     "s.course_name, s.score, s.modifier, s.create_time, s.update_time " +
                     "FROM score s JOIN student st ON s.student_id = st.id ORDER BY s.id DESC";
        List<Score> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Score findById(int id) throws SQLException {
        String sql = "SELECT s.id, s.student_id, st.student_no, st.name AS student_name, " +
                     "s.course_name, s.score, s.modifier, s.create_time, s.update_time " +
                     "FROM score s JOIN student st ON s.student_id = st.id WHERE s.id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public int insert(Score sc) throws SQLException {
        String sql = "INSERT INTO score (student_id, course_name, score, modifier) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sc.getStudentId());
            ps.setString(2, sc.getCourseName());
            ps.setBigDecimal(3, sc.getScore());
            ps.setString(4, sc.getModifier());
            return ps.executeUpdate();
        }
    }

    public boolean existsByStudentAndCourse(int studentId, String courseName) throws SQLException {
        String sql = "SELECT COUNT(*) FROM score WHERE student_id = ? AND course_name = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setString(2, courseName);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public int updateScore(int id, BigDecimal score, String modifier) throws SQLException {
        String sql = "UPDATE score SET score = ?, modifier = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, score);
            ps.setString(2, modifier);
            ps.setInt(3, id);
            return ps.executeUpdate();
        }
    }

    public int deleteById(int id) throws SQLException {
        String sql = "DELETE FROM score WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    public int countByStudentId(int studentId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM score WHERE student_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private Score mapRow(ResultSet rs) throws SQLException {
        Score sc = new Score();
        sc.setId(rs.getInt("id"));
        sc.setStudentId(rs.getInt("student_id"));
        sc.setStudentNo(rs.getString("student_no"));
        sc.setStudentName(rs.getString("student_name"));
        sc.setCourseName(rs.getString("course_name"));
        sc.setScore(rs.getBigDecimal("score"));
        sc.setModifier(rs.getString("modifier"));
        sc.setCreateTime(rs.getTimestamp("create_time"));
        sc.setUpdateTime(rs.getTimestamp("update_time"));
        return sc;
    }
}
