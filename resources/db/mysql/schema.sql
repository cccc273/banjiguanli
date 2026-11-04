CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(32) NOT NULL,
    password VARCHAR(100) NOT NULL,
    real_name VARCHAR(32) NOT NULL,
    role VARCHAR(16) NOT NULL,
    student_id BIGINT NULL,
    status TINYINT NOT NULL DEFAULT 1,
    last_login_at DATETIME NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    deleted TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_user_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS tb_class (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    class_code VARCHAR(16) NOT NULL,
    class_name VARCHAR(64) NOT NULL,
    college VARCHAR(64) NULL,
    major VARCHAR(64) NULL,
    grade_year INT NULL,
    head_teacher VARCHAR(32) NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    deleted TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_class_code (class_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS tb_student (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sno VARCHAR(20) NOT NULL,
    name VARCHAR(32) NOT NULL,
    gender VARCHAR(4) NULL,
    class_id BIGINT NOT NULL,
    phone VARCHAR(20) NULL,
    email VARCHAR(64) NULL,
    enroll_year INT NULL,
    status TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    deleted TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_student_sno (sno),
    KEY idx_student_class (class_id),
    KEY idx_student_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS tb_term (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    term_code VARCHAR(20) NOT NULL,
    term_name VARCHAR(64) NOT NULL,
    start_date DATE NULL,
    end_date DATE NULL,
    is_current TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_term_code (term_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS tb_course (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_code VARCHAR(20) NOT NULL,
    course_name VARCHAR(64) NOT NULL,
    credit DECIMAL(3,1) NOT NULL,
    teacher_id BIGINT NOT NULL,
    class_id BIGINT NOT NULL,
    term_id BIGINT NOT NULL,
    usual_weight DECIMAL(3,2) NOT NULL DEFAULT 0.30,
    exam_weight DECIMAL(3,2) NOT NULL DEFAULT 0.70,
    full_score INT NOT NULL DEFAULT 100,
    pass_score INT NOT NULL DEFAULT 60,
    status TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    deleted TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_course (course_code, class_id, term_id),
    KEY idx_course_term (term_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS tb_score (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    usual_score DECIMAL(5,1) NOT NULL,
    exam_score DECIMAL(5,1) NOT NULL,
    total_score DECIMAL(5,1) NOT NULL,
    is_pass TINYINT NOT NULL,
    status VARCHAR(16) NOT NULL,
    remark VARCHAR(255) NULL,
    created_by BIGINT NULL,
    updated_by BIGINT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    UNIQUE KEY uk_score_student_course (student_id, course_id),
    KEY idx_score_course_status (course_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS tb_score_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    score_id BIGINT NULL,
    course_id BIGINT NULL,
    student_id BIGINT NULL,
    action VARCHAR(16) NOT NULL,
    old_total DECIMAL(5,1) NULL,
    new_total DECIMAL(5,1) NULL,
    operator_id BIGINT NULL,
    operator_name VARCHAR(32) NULL,
    created_at DATETIME NOT NULL,
    KEY idx_score_log_course (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
