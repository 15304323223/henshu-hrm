-- demo 初始数据。sys_user 的密码由 DemoDataInitializer 在启动时用 BCrypt 加密后回写，
-- 避免把某个人工生成的哈希硬编码进仓库。

INSERT INTO sys_user (username, password, nickname, status)
VALUES ('admin', 'INIT', '系统管理员', 0);

INSERT INTO hrm_dept (parent_id, name, sort, status)
VALUES (0, '衡枢科技', 0, 0);

INSERT INTO hrm_dept (parent_id, name, sort, status)
VALUES (1, '研发中心', 1, 0);

INSERT INTO hrm_dept (parent_id, name, sort, status)
VALUES (1, '人力资源部', 2, 0);

INSERT INTO hrm_dept (parent_id, name, sort, status)
VALUES (2, '平台组', 1, 0);

INSERT INTO hrm_employee (employee_no, name, gender, mobile, email, dept_id, post_name, hire_date, status, remark)
VALUES ('E1001', '杨博', 1, '13800000001', 'yangbo@hengshu.cn', 2, 'Java 后端工程师', '2023-03-01', 1, '文件中心负责人');

INSERT INTO hrm_employee (employee_no, name, gender, mobile, email, dept_id, post_name, hire_date, status, remark)
VALUES ('E1002', '林夕', 2, '13800000002', 'linxi@hengshu.cn', 3, 'HRBP', '2024-06-17', 1, NULL);

INSERT INTO hrm_employee (employee_no, name, gender, mobile, email, dept_id, post_name, hire_date, status, remark)
VALUES ('E1003', '陈默', 1, '13800000003', 'chenmo@hengshu.cn', 4, '高级开发工程师', '2022-09-05', 1, NULL);

INSERT INTO hrm_salary_option (code, name, type, tax_enabled, enabled, sort)
VALUES (1001, '基本工资', 1, 1, 1, 1);

INSERT INTO hrm_salary_option (code, name, type, tax_enabled, enabled, sort)
VALUES (1002, '岗位津贴', 1, 1, 1, 2);

INSERT INTO hrm_salary_option (code, name, type, tax_enabled, enabled, sort)
VALUES (2001, '绩效奖金', 2, 1, 1, 3);

INSERT INTO hrm_salary_option (code, name, type, tax_enabled, enabled, sort)
VALUES (3001, '个人社保', 3, 0, 1, 4);

INSERT INTO hrm_performance_assessment (name, assess_year, assess_month, employee_id, status)
VALUES ('2026年12月绩效', 2026, 12, 1, 0);

INSERT INTO hrm_performance_quota (assessment_id, name, weight, score_type, target_value, sort)
VALUES (1, '需求交付及时率', 40, 1, '≥ 95%', 1);

INSERT INTO hrm_performance_quota (assessment_id, name, weight, score_type, target_value, sort)
VALUES (1, '线上故障数', 30, 1, '≤ 2 次', 2);

INSERT INTO hrm_performance_quota (assessment_id, name, weight, score_type, target_value, sort)
VALUES (1, '团队协作与知识沉淀', 30, 2, '季度内 ≥ 2 次分享', 3);

INSERT INTO hrm_attendance_clock (employee_id, clock_time, type, source_type, address)
VALUES (1, DATEADD('HOUR', -9, CURRENT_TIMESTAMP), 1, 2, '上海市浦东新区张江');

INSERT INTO hrm_attendance_clock (employee_id, clock_time, type, source_type, address)
VALUES (1, DATEADD('HOUR', -1, CURRENT_TIMESTAMP), 2, 2, '上海市浦东新区张江');