package com.chenchen.banjiguanli.service;

import com.chenchen.banjiguanli.dao.StudentDao;
import com.chenchen.banjiguanli.entity.Student;

import java.sql.SQLException;
import java.util.List;

/**
 * 学生业务层：包含业务校验，例如姓名/学号不能为空、学号不能重复。
 */
public class StudentService {

    private final StudentDao studentDao = new StudentDao();

    public List<Student> list() throws SQLException {
        return studentDao.findAll();
    }

    public void add(Student s) throws SQLException {
        if (s.getName() == null || s.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("姓名不能为空");
        }
        if (s.getStudentNo() == null || s.getStudentNo().trim().isEmpty()) {
            throw new IllegalArgumentException("学号不能为空");
        }
        String studentNo = s.getStudentNo().trim();
        if (studentDao.existsByStudentNo(studentNo)) {
            throw new IllegalArgumentException("学号已存在：" + studentNo);
        }
        s.setStudentNo(studentNo);
        studentDao.insert(s);
    }

    public Student findById(int id) throws SQLException {
        return studentDao.findById(id);
    }

    public void update(Student s) throws SQLException {
        if (s.getId() == null) {
            throw new IllegalArgumentException("学生 ID 不能为空");
        }
        if (s.getName() == null || s.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("姓名不能为空");
        }
        if (s.getStudentNo() == null || s.getStudentNo().trim().isEmpty()) {
            throw new IllegalArgumentException("学号不能为空");
        }
        String studentNo = s.getStudentNo().trim();
        if (studentDao.existsByStudentNoExcludeId(studentNo, s.getId())) {
            throw new IllegalArgumentException("学号已被其他学生占用：" + studentNo);
        }
        s.setStudentNo(studentNo);
        studentDao.update(s);
    }

    /**
     * 删除学生：先检查是否有关联成绩，有则拒绝删除并提示。
     */
    public void delete(int id, ScoreService scoreService) throws SQLException {
        // 引用 ScoreService 来判断是否存在关联成绩
        long relatedCount = scoreService.countByStudentId(id);
        if (relatedCount > 0) {
            throw new IllegalArgumentException("该学生存在 " + relatedCount + " 条成绩记录，请先删除所有成绩后再删除学生");
        }
        studentDao.deleteById(id);
    }
}
