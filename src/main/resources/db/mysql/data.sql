-- 可选初始化数据（生产环境建议只保留管理员账号，业务数据由系统导入）
USE `hengshu_hrm`;

INSERT INTO `sys_user` (`username`, `password`, `nickname`, `status`)
VALUES ('admin', 'INIT', '系统管理员', 0)
ON DUPLICATE KEY UPDATE `username` = `username`;
-- 密码为 INIT 的账号会在应用启动时被 InitPasswordRunner 用 BCrypt 写入初始密码 123456，
-- 首次登录后请立即修改。

INSERT INTO `hrm_salary_option` (`code`, `name`, `type`, `tax_enabled`, `enabled`, `sort`)
VALUES (1001, '基本工资', 1, 1, 1, 1),
       (1002, '岗位津贴', 1, 1, 1, 2),
       (2001, '绩效奖金', 2, 1, 1, 3),
       (3001, '个人社保', 3, 0, 1, 4);