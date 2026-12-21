-- ============================================================
-- 衡枢人力资源系统 MySQL 8 建表脚本
-- 规范：utf8mb4 / InnoDB / 逻辑删除 deleted / 审计字段 creator·create_time·updater·update_time
-- 说明：assess_year、assess_month 刻意不叫 year、month，这两个是 MySQL 关键字，
--       MyBatis-Plus 自动生成的 SQL 不会给列名加反引号，用关键字会直接报语法错误。
-- ============================================================
CREATE DATABASE IF NOT EXISTS `hengshu_hrm` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE `hengshu_hrm`;

CREATE TABLE IF NOT EXISTS `sys_user`
(
    `id`          bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `username`    varchar(64)  NOT NULL COMMENT '登录账号',
    `password`    varchar(128) NOT NULL COMMENT 'BCrypt 密码',
    `nickname`    varchar(64)  DEFAULT NULL COMMENT '昵称',
    `status`      tinyint      NOT NULL DEFAULT 0 COMMENT '状态：0 正常 1 停用',
    `creator`     varchar(64)  DEFAULT '' COMMENT '创建人',
    `create_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`     varchar(64)  DEFAULT '' COMMENT '更新人',
    `update_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`     tinyint      NOT NULL DEFAULT 0 COMMENT '是否删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sys_user_username` (`username`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='系统用户';

CREATE TABLE IF NOT EXISTS `hrm_dept`
(
    `id`                 bigint      NOT NULL AUTO_INCREMENT COMMENT '主键',
    `parent_id`          bigint      NOT NULL DEFAULT 0 COMMENT '父部门 ID，0 为根',
    `name`               varchar(64) NOT NULL COMMENT '部门名称',
    `leader_employee_id` bigint      DEFAULT NULL COMMENT '负责人（员工 ID）',
    `sort`               int         NOT NULL DEFAULT 0 COMMENT '排序',
    `status`             tinyint     NOT NULL DEFAULT 0 COMMENT '状态：0 启用 1 停用',
    `creator`            varchar(64) DEFAULT '',
    `create_time`        datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater`            varchar(64) DEFAULT '',
    `update_time`        datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`            tinyint     NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_hrm_dept_parent` (`parent_id`, `deleted`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='部门';

CREATE TABLE IF NOT EXISTS `hrm_employee`
(
    `id`          bigint      NOT NULL AUTO_INCREMENT COMMENT '主键',
    `employee_no` varchar(32) NOT NULL COMMENT '工号',
    `name`        varchar(64) NOT NULL COMMENT '姓名',
    `gender`      tinyint     NOT NULL DEFAULT 1 COMMENT '性别：1 男 2 女',
    `mobile`      varchar(20)  DEFAULT NULL COMMENT '手机号',
    `email`       varchar(128) DEFAULT NULL COMMENT '邮箱',
    `dept_id`     bigint       DEFAULT NULL COMMENT '部门 ID',
    `post_name`   varchar(64)  DEFAULT NULL COMMENT '岗位名称',
    `hire_date`   date         DEFAULT NULL COMMENT '入职日期',
    `status`      tinyint     NOT NULL DEFAULT 1 COMMENT '状态：1 在职 2 离职',
    `remark`      varchar(500) DEFAULT NULL COMMENT '备注',
    `version`     int         NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
    `creator`     varchar(64)  DEFAULT '',
    `create_time` datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater`     varchar(64)  DEFAULT '',
    `update_time` datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     tinyint     NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_hrm_employee_no` (`employee_no`),
    KEY `idx_hrm_employee_dept` (`dept_id`, `deleted`),
    KEY `idx_hrm_employee_name` (`name`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='员工';

CREATE TABLE IF NOT EXISTS `hrm_attendance_clock`
(
    `id`          bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `employee_id` bigint        NOT NULL COMMENT '员工 ID',
    `clock_time`  datetime      NOT NULL COMMENT '打卡时间',
    `type`        tinyint       NOT NULL COMMENT '类型：1 上班 2 下班',
    `source_type` tinyint       NOT NULL DEFAULT 2 COMMENT '来源：1 网页 2 移动端 3 考勤机',
    `address`     varchar(255)  DEFAULT NULL COMMENT '打卡地址',
    `longitude`   decimal(10, 6) DEFAULT NULL COMMENT '经度',
    `latitude`    decimal(10, 6) DEFAULT NULL COMMENT '纬度',
    `remark`      varchar(255)  DEFAULT NULL COMMENT '备注',
    `creator`     varchar(64)   DEFAULT '',
    `create_time` datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater`     varchar(64)   DEFAULT '',
    `update_time` datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     tinyint       NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_hrm_clock_emp_time` (`employee_id`, `clock_time`, `deleted`),
    KEY `idx_hrm_clock_time` (`clock_time`, `deleted`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='考勤打卡记录';

CREATE TABLE IF NOT EXISTS `hrm_performance_assessment`
(
    `id`             bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`           varchar(128) NOT NULL COMMENT '考核名称',
    `assess_year`    int          NOT NULL COMMENT '考核年度',
    `assess_month`   int          NOT NULL COMMENT '考核月份',
    `employee_id`    bigint       NOT NULL COMMENT '被考核员工',
    `status`         tinyint      NOT NULL DEFAULT 0 COMMENT '状态：0 草稿 1 已自评 2 已复核',
    `self_score`     decimal(10, 2) DEFAULT NULL COMMENT '自评总分',
    `reviewer_score` decimal(10, 2) DEFAULT NULL COMMENT '复核总分',
    `final_score`    decimal(10, 2) DEFAULT NULL COMMENT '最终得分',
    `comment`        varchar(1000) DEFAULT NULL COMMENT '评语',
    `submit_time`    datetime      DEFAULT NULL COMMENT '提交时间',
    `creator`        varchar(64)   DEFAULT '',
    `create_time`    datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater`        varchar(64)   DEFAULT '',
    `update_time`    datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`        tinyint      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_hrm_assess_emp_period` (`employee_id`, `assess_year`, `assess_month`, `deleted`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='绩效考核单';

CREATE TABLE IF NOT EXISTS `hrm_performance_quota`
(
    `id`             bigint         NOT NULL AUTO_INCREMENT COMMENT '主键',
    `assessment_id`  bigint         NOT NULL COMMENT '考核单 ID',
    `name`           varchar(255)   NOT NULL COMMENT '指标名称',
    `weight`         decimal(10, 2) NOT NULL DEFAULT 0 COMMENT '权重（%）',
    `score_type`     tinyint        NOT NULL DEFAULT 1 COMMENT '打分类型：1 量化 2 定性',
    `target_value`   varchar(500)   DEFAULT NULL COMMENT '目标值',
    `actual_value`   varchar(500)   DEFAULT NULL COMMENT '实际值',
    `self_score`     decimal(10, 2) DEFAULT NULL COMMENT '自评得分',
    `reviewer_score` decimal(10, 2) DEFAULT NULL COMMENT '复核得分',
    `final_score`    decimal(10, 2) DEFAULT NULL COMMENT '最终得分',
    `sort`           int            NOT NULL DEFAULT 0 COMMENT '排序',
    `creator`        varchar(64)    DEFAULT '',
    `create_time`    datetime       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater`        varchar(64)    DEFAULT '',
    `update_time`    datetime       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`        tinyint        NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_hrm_quota_assessment` (`assessment_id`, `deleted`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='绩效指标';

CREATE TABLE IF NOT EXISTS `hrm_salary_option`
(
    `id`          bigint      NOT NULL AUTO_INCREMENT COMMENT '主键',
    `code`        int         NOT NULL COMMENT '薪资项编码',
    `name`        varchar(64) NOT NULL COMMENT '薪资项名称',
    `type`        tinyint     NOT NULL DEFAULT 1 COMMENT '类型：1 固定 2 浮动 3 扣款',
    `tax_enabled` tinyint     NOT NULL DEFAULT 1 COMMENT '是否参与计税',
    `enabled`     tinyint     NOT NULL DEFAULT 1 COMMENT '是否启用',
    `sort`        int         NOT NULL DEFAULT 0 COMMENT '排序',
    `creator`     varchar(64)  DEFAULT '',
    `create_time` datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater`     varchar(64)  DEFAULT '',
    `update_time` datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     tinyint     NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_hrm_salary_option_code` (`code`, `deleted`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='薪资项';