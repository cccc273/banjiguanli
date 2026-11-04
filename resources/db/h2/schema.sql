CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(32) NOT NULL,
    password VARCHAR(100) NOT NULL,
    real_name VARCHAR(32) NOT NULL,
    role VARCHAR(16) NOT NULL,
    student_id BIGINT,
    status TINYINT NOT NULL DEFAULT 1,
    last_login_at DATETIME,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    deleted TINYINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_user_username UNIQUE (username)
);

CREATE TABLE IF NOT EXISTS tb_class (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    class_code VARCHAR(16) NOT NULL,
    class_name VARCHAR(64) NOT NULL,
    college VARCHAR(64),
    major VARCHAR(64),
    grade_year INT,
    head_teacher VARCHAR(32),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    deleted TINYINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_class_code UNIQUE (class_code)
);

CREATE TABLE IF NOT EXISTS tb_student (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sno VARCHAR(20) NOT NULL,
    name VARCHAR(32) NOT NULL,
    gender VARCHAR(4),
    class_id BIGINT NOT NULL,
    phone VARCHAR(20),
    email VARCHAR(64),
    enroll_year INT,
    status TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    deleted TINYINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_student_sno UNIQUE (sno)
);
CREATE INDEX IF NOT EXISTS idx_student_class ON tb_student (class_id);
CREATE INDEX IF NOT EXISTS idx_student_name ON tb_student (name);

CREATE TABLE IF NOT EXISTS tb_term (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    term_code VARCHAR(20) NOT NULL,
    term_name VARCHAR(64) NOT NULL,
    start_date DATE,
    end_date DATE,
    is_current TINYINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_term_code UNIQUE (term_code)
);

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
    CONSTRAINT uk_course UNIQUE (course_code, class_id, term_id)
);
CREATE INDEX IF NOT EXISTS idx_course_term ON tb_course (term_id);

CREATE TABLE IF NOT EXISTS tb_score (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    usual_score DECIMAL(5,1) NOT NULL,
    exam_score DECIMAL(5,1) NOT NULL,
    total_score DECIMAL(5,1) NOT NULL,
    is_pass TINYINT NOT NULL,
    status VARCHAR(16) NOT NULL,
    remark VARCHAR(255),
    created_by BIGINT,
    updated_by BIGINT,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT uk_score_student_course UNIQUE (student_id, course_id)
);
CREATE INDEX IF NOT EXISTS idx_score_course_status ON tb_score (course_id, status);

CREATE TABLE IF NOT EXISTS tb_score_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    score_id BIGINT,
    course_id BIGINT,
    student_id BIGINT,
    action VARCHAR(16) NOT NULL,
    old_total DECIMAL(5,1),
    new_total DECIMAL(5,1),
    operator_id BIGINT,
    operator_name VARCHAR(32),
    created_at DATETIME NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_score_log_course ON tb_score_log (course_id);
