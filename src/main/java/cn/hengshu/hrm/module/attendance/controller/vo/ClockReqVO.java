package cn.hengshu.hrm.module.attendance.controller.vo;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ClockReqVO {

    @NotNull(message = "员工 ID 不能为空")
    private Long employeeId;

    /** 1 上班，2 下班 */
    @NotNull(message = "打卡类型不能为空")
    @Min(value = 1, message = "打卡类型只能是 1 或 2")
    @Max(value = 2, message = "打卡类型只能是 1 或 2")
    private Integer type;

    @Min(value = 1, message = "来源类型不合法")
    @Max(value = 3, message = "来源类型不合法")
    private Integer sourceType;

    private String address;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private String remark;
}