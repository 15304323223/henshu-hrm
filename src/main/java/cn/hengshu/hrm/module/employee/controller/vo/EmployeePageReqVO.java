package cn.hengshu.hrm.module.employee.controller.vo;

import cn.hengshu.hrm.framework.common.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class EmployeePageReqVO extends PageParam {

    /** 姓名模糊匹配 */
    private String name;

    private Long deptId;

    /** 1 在职，2 离职 */
    private Integer status;

    private String employeeNo;
}