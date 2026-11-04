package com.example.banjiguanli.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.banjiguanli.common.BizException;
import com.example.banjiguanli.common.ErrorCode;
import com.example.banjiguanli.common.PageResult;
import com.example.banjiguanli.dto.StudentForm;
import com.example.banjiguanli.entity.Student;
import com.example.banjiguanli.entity.SysUser;
import com.example.banjiguanli.mapper.StudentMapper;
import com.example.banjiguanli.mapper.SysUserMapper;
import com.example.banjiguanli.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentMapper studentMapper;
    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public PageResult<Student> page(String keyword, long page, long size) {
        LambdaQueryWrapper<Student> wrapper = Wrappers.lambdaQuery();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(q -> q.like(Student::getName, keyword).or().like(Student::getSno, keyword));
        }
        wrapper.orderByAsc(Student::getSno);
        Page<Student> result = studentMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(result);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(StudentForm form) {
        Long exists = studentMapper.selectCount(Wrappers.<Student>lambdaQuery().eq(Student::getSno, form.getSno()));
        if (exists != null && exists > 0) {
            throw new BizException(ErrorCode.CONFLICT, "学号已存在：" + form.getSno());
        }
        LocalDateTime now = LocalDateTime.now();
        Student student = new Student();
        student.setSno(form.getSno());
        student.setName(form.getName());
        student.setGender(form.getGender());
        student.setClassId(form.getClassId());
        student.setPhone(form.getPhone());
        student.setEmail(form.getEmail());
        student.setEnrollYear(form.getEnrollYear());
        student.setStatus(form.getStatus() == null ? 1 : form.getStatus());
        student.setCreatedAt(now);
        student.setUpdatedAt(now);
        studentMapper.insert(student);

        SysUser account = new SysUser();
        account.setUsername(form.getSno());
        account.setPassword(passwordEncoder.encode("123456"));
        account.setRealName(form.getName());
        account.setRole("STUDENT");
        account.setStudentId(student.getId());
        account.setStatus(1);
        account.setCreatedAt(now);
        account.setUpdatedAt(now);
        userMapper.insert(account);
        return student.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, StudentForm form) {
        Student student = studentMapper.selectById(id);
        if (student == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "学生不存在");
        }
        Long duplicated = studentMapper.selectCount(Wrappers.<Student>lambdaQuery()
                .eq(Student::getSno, form.getSno()).ne(Student::getId, id));
        if (duplicated != null && duplicated > 0) {
            throw new BizException(ErrorCode.CONFLICT, "学号已被其他学生使用：" + form.getSno());
        }
        student.setSno(form.getSno());
        student.setName(form.getName());
        student.setGender(form.getGender());
        student.setClassId(form.getClassId());
        student.setPhone(form.getPhone());
        student.setEmail(form.getEmail());
        student.setEnrollYear(form.getEnrollYear());
        student.setUpdatedAt(LocalDateTime.now());
        studentMapper.updateById(student);

        SysUser account = userMapper.selectOne(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getStudentId, id));
        if (account != null) {
            account.setUsername(form.getSno());
            account.setRealName(form.getName());
            account.setUpdatedAt(LocalDateTime.now());
            userMapper.updateById(account);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Student student = studentMapper.selectById(id);
        if (student == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "学生不存在");
        }
        studentMapper.deleteById(id);
        SysUser account = userMapper.selectOne(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getStudentId, id));
        if (account != null) {
            userMapper.deleteById(account.getId());
        }
    }
}
