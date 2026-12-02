package com.chenchen.banjiguanli.dao;

import com.chenchen.banjiguanli.entity.Student;
import com.chenchen.banjiguanli.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 学生表的数据访问对象，全部使用 PreparedStatement，资源用 try-with-resources 自动关闭。
 */
public class StudentDao {

    public List<Student> findAll() throws SQLException {
        String sql = "SELECT id, student_no, name, class_name, create_time FROM student ORDER BY id DESC";
        List<Student> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public int insert(Student s) throws SQLException {
        String sql = "INSERT INTO student (student_no, name, class_name) VALUES (?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getStudentNo());
            ps.setString(2, s.getName());
            ps.setString(3, s.getClassName());
            return ps.executeUpdate();
        }
    }

    public boolean existsByStudentNo(String studentNo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM student WHERE student_no = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentNo);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    /** 按学号查询，排除指定 id（用于编辑时校验学号重复） */
    public boolean existsByStudentNoExcludeId(String studentNo, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM student WHERE student_no = ? AND id != ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentNo);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public Student findById(int id) throws SQLException {
        String sql = "SELECT id, student_no, name, class_name, create_time FROM student WHERE id = ?";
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

    public int update(Student s) throws SQLException {
        String sql = "UPDATE student SET student_no = ?, name = ?, class_name = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getStudentNo());
            ps.setString(2, s.getName());
            ps.setString(3, s.getClassName());
            ps.setInt(4, s.getId());
            return ps.executeUpdate();
        }
    }

    public int deleteById(int id) throws SQLException {
        String sql = "DELETE FROM student WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getInt("id"));
        s.setStudentNo(rs.getString("student_no"));
        s.setName(rs.getString("name"));
        s.setClassName(rs.getString("class_name"));
        s.setCreateTime(rs.getTimestamp("create_time"));
        return s;
    }
}
