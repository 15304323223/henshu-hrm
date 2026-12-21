package cn.hengshu.hrm.module.attendance.dal.dataobject;

import cn.hengshu.hrm.framework.mybatis.BaseDO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("hrm_attendance_clock")
public class AttendanceClockDO extends BaseDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long employeeId;

    private LocalDateTime clockTime;

    /** 1 上班，2 下班 */
    private Integer type;

    /** 1 网页，2 移动端，3 考勤机 */
    private Integer sourceType;

    private String address;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private String remark;
}