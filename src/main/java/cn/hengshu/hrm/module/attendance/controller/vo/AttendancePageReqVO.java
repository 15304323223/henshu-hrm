package cn.hengshu.hrm.module.attendance.controller.vo;

import cn.hengshu.hrm.framework.common.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class AttendancePageReqVO extends PageParam {

    private Long employeeId;

    /** 统计年月，二者都传才生效 */
    private Integer year;

    private Integer month;
}