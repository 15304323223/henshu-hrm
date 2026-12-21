-- H2 (MODE=MySQL) 初始化脚本，供 demo profile 直接启动使用
-- 与 db/mysql/schema.sql 字段保持一致；H2 不支持 ON UPDATE CURRENT_TIMESTAMP，故省略

DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user
(
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(64)  NOT NULL,
    password    VARCHAR(128) NOT NULL,
    nickname    VARCHAR(64),
    status      TINYINT      NOT NULL DEFAULT 0,
    creator     VARCHAR(64)  DEFAULT '',
    create_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updater     VARCHAR(64)  DEFAULT '',
    update_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted     TINYINT      NOT NULL DEFAULT 0,
    CONSTRAINT uk_sys_user_username UNIQUE (username)
);

DROP TABLE IF EXISTS hrm_dept;
CREATE TABLE hrm_dept
(
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_id          BIGINT      NOT NULL DEFAULT 0,
    name               VARCHAR(64) NOT NULL,
    leader_employee_id BIGINT,
    sort               INT         NOT NULL DEFAULT 0,
    status             TINYINT     NOT NULL DEFAULT 0,
    creator            VARCHAR(64) DEFAULT '',
    create_time        TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updater            VARCHAR(64) DEFAULT '',
    update_time        TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted            TINYINT     NOT NULL DEFAULT 0
);

DROP TABLE IF EXISTS hrm_employee;
CREATE TABLE hrm_employee
(
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_no VARCHAR(32)  NOT NULL,
    name        VARCHAR(64)  NOT NULL,
    gender      TINYINT      NOT NULL DEFAULT 1,
    mobile      VARCHAR(20),
    email       VARCHAR(128),
    dept_id     BIGINT,
    post_name   VARCHAR(64),
    hire_date   DATE,
    status      TINYINT      NOT NULL DEFAULT 1,
    remark      VARCHAR(500),
    version     INT          NOT NULL DEFAULT 0,
    creator     VARCHAR(64)  DEFAULT '',
    create_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updater     VARCHAR(64)  DEFAULT '',
    update_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted     TINYINT      NOT NULL DEFAULT 0,
    CONSTRAINT uk_hrm_employee_no UNIQUE (employee_no)
);

DROP TABLE IF EXISTS hrm_attendance_clock;
CREATE TABLE hrm_attendance_clock
(
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT      NOT NULL,
    clock_time  TIMESTAMP   NOT NULL,
    type        TINYINT     NOT NULL,
    source_type TINYINT     NOT NULL DEFAULT 2,
    address     VARCHAR(255),
    longitude   DECIMAL(10, 6),
    latitude    DECIMAL(10, 6),
    remark      VARCHAR(255),
    creator     VARCHAR(64) DEFAULT '',
    create_time TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updater     VARCHAR(64) DEFAULT '',
    update_time TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted     TINYINT     NOT NULL DEFAULT 0
);

DROP TABLE IF EXISTS hrm_performance_assessment;
CREATE TABLE hrm_performance_assessment
(
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(128) NOT NULL,
    assess_year    INT          NOT NULL,
    assess_month   INT          NOT NULL,
    employee_id    BIGINT       NOT NULL,
    status         TINYINT      NOT NULL DEFAULT 0,
    self_score     DECIMAL(10, 2),
    reviewer_score DECIMAL(10, 2),
    final_score    DECIMAL(10, 2),
    comment        VARCHAR(1000),
    submit_time    TIMESTAMP,
    creator        VARCHAR(64) DEFAULT '',
    create_time    TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updater        VARCHAR(64) DEFAULT '',
    update_time    TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted        TINYINT     NOT NULL DEFAULT 0
);

DROP TABLE IF EXISTS hrm_performance_quota;
CREATE TABLE hrm_performance_quota
(
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    assessment_id  BIGINT      NOT NULL,
    name           VARCHAR(255) NOT NULL,
    weight         DECIMAL(10, 2) NOT NULL DEFAULT 0,
    score_type     TINYINT     NOT NULL DEFAULT 1,
    target_value   VARCHAR(500),
    actual_value   VARCHAR(500),
    self_score     DECIMAL(10, 2),
    reviewer_score DECIMAL(10, 2),
    final_score    DECIMAL(10, 2),
    sort           INT          NOT NULL DEFAULT 0,
    creator        VARCHAR(64) DEFAULT '',
    create_time    TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updater        VARCHAR(64) DEFAULT '',
    update_time    TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted        TINYINT     NOT NULL DEFAULT 0
);

DROP TABLE IF EXISTS hrm_salary_option;
CREATE TABLE hrm_salary_option
(
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    code        INT         NOT NULL,
    name        VARCHAR(64) NOT NULL,
    type        TINYINT     NOT NULL DEFAULT 1,
    tax_enabled TINYINT     NOT NULL DEFAULT 1,
    enabled     TINYINT     NOT NULL DEFAULT 1,
    sort        INT         NOT NULL DEFAULT 0,
    creator     VARCHAR(64) DEFAULT '',
    create_time TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updater     VARCHAR(64) DEFAULT '',
    update_time TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted     TINYINT     NOT NULL DEFAULT 0
);