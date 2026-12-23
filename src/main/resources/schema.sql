-- ============================================================
-- ClassScoreHub 数据库结构（H2，MySQL 兼容模式）
-- 表前缀 t_ 表示业务表；成绩表采用 (学生, 科目, 学期) 唯一约束，
-- 保证同一学生同一科目同一学期只有一条记录，录入即“新增或修改”。
-- ============================================================

CREATE TABLE IF NOT EXISTS t_teacher (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    tno     VARCHAR(20)  NOT NULL UNIQUE,
    name    VARCHAR(40)  NOT NULL,
    pwd     VARCHAR(64)  NOT NULL
);

CREATE TABLE IF NOT EXISTS t_student (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    sno        VARCHAR(20) NOT NULL UNIQUE,
    name       VARCHAR(40) NOT NULL,
    class_name VARCHAR(40) NOT NULL,
    pwd        VARCHAR(64) NOT NULL
);

CREATE TABLE IF NOT EXISTS t_subject (
    id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    code   VARCHAR(20)  NOT NULL UNIQUE,
    name   VARCHAR(40)  NOT NULL,
    credit DECIMAL(3, 1) NOT NULL
);

CREATE TABLE IF NOT EXISTS t_score (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT      NOT NULL,
    subject_id BIGINT      NOT NULL,
    term       VARCHAR(20) NOT NULL,
    score      DECIMAL(4, 1),
    updated_at TIMESTAMP,
    CONSTRAINT uk_score UNIQUE (student_id, subject_id, term),
    CONSTRAINT fk_score_student FOREIGN KEY (student_id) REFERENCES t_student (id),
    CONSTRAINT fk_score_subject FOREIGN KEY (subject_id) REFERENCES t_subject (id)
);

CREATE INDEX IF NOT EXISTS idx_score_subject_term ON t_score (subject_id, term);
CREATE INDEX IF NOT EXISTS idx_student_class ON t_student (class_name);
