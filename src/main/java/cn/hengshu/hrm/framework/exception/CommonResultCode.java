package cn.hengshu.hrm.framework.exception;

/**
 * 错误码。采用「模块 + 场景」分段，方便前端按码做兜底提示。
 */
public interface CommonResultCode {

    int SUCCESS = 0;
    int BAD_REQUEST = 400;
    int UNAUTHORIZED = 401;
    int FORBIDDEN = 403;
    int NOT_FOUND = 404;
    int ERROR = 500;

    /* 账号 1-001-xxx */
    int AUTH_LOGIN_FAILED = 1_001_001_000;
    int AUTH_TOKEN_INVALID = 1_001_002_000;

    /* 员工 1-002-xxx */
    int EMPLOYEE_NOT_EXISTS = 1_002_001_000;
    int EMPLOYEE_NO_DUPLICATE = 1_002_002_000;
    int EMPLOYEE_STATUS_INVALID = 1_002_003_000;

    /* 部门 1-003-xxx */
    int DEPT_NOT_EXISTS = 1_003_001_000;
    int DEPT_PARENT_ERROR = 1_003_002_000;
    int DEPT_HAS_CHILDREN = 1_003_003_000;
    int DEPT_HAS_EMPLOYEE = 1_003_004_000;

    /* 考勤 1-004-xxx */
    int ATTENDANCE_ALREADY_CLOCKED = 1_004_001_000;

    /* 绩效 1-005-xxx */
    int ASSESSMENT_NOT_EXISTS = 1_005_001_000;
    int ASSESSMENT_STATUS_ERROR = 1_005_002_000;
    int ASSESSMENT_WEIGHT_ERROR = 1_005_003_000;

    /* 薪资 1-006-xxx */
    int SALARY_OPTION_NOT_EXISTS = 1_006_001_000;
    int SALARY_OPTION_CODE_DUPLICATE = 1_006_002_000;
}