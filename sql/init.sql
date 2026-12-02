-- 班级学生成绩管理 数据库初始化脚本
DROP DATABASE IF EXISTS banjiguanli;
CREATE DATABASE banjiguanli DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE banjiguanli;

-- 系统用户表（登录用）
CREATE TABLE sys_user (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  username    VARCHAR(50) NOT NULL UNIQUE COMMENT '登录名',
  password    VARCHAR(64) NOT NULL COMMENT '密码(MD5)',
  real_name   VARCHAR(50) NOT NULL COMMENT '真实姓名',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户';

-- 学生表
CREATE TABLE student (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  student_no  VARCHAR(20) NOT NULL UNIQUE COMMENT '学号',
  name        VARCHAR(50) NOT NULL COMMENT '姓名',
  class_name  VARCHAR(50) DEFAULT NULL COMMENT '班级',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生';

-- 成绩表
CREATE TABLE score (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  student_id  INT NOT NULL COMMENT '学生ID',
  course_name VARCHAR(50) NOT NULL COMMENT '课程名称',
  score       DECIMAL(5,2) NOT NULL COMMENT '分数(0-100)',
  modifier    VARCHAR(50) DEFAULT NULL COMMENT '最后修改人',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '录入时间',
  update_time DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_student_course (student_id, course_name),
  CONSTRAINT fk_score_student FOREIGN KEY (student_id) REFERENCES student(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩';

-- 测试数据
INSERT INTO sys_user (username, password, real_name) VALUES
('admin',   'e10adc3949ba59abbe56e057f20f883e', '陈琛'),
('teacher', 'e10adc3949ba59abbe56e057f20f883e', '张老师');

INSERT INTO student (student_no, name, class_name) VALUES
('2024001', '李明', '软件工程2班'),
('2024002', '王芳', '软件工程2班'),
('2024003', '赵强', '软件工程2班');

INSERT INTO score (student_id, course_name, score, modifier) VALUES
(1, 'Java程序设计', 88.5, '陈琛'),
(1, '数据库原理',   92.0, '陈琛'),
(2, 'Java程序设计', 75.0, '陈琛'),
(3, 'Java程序设计', 66.5, '陈琛');
