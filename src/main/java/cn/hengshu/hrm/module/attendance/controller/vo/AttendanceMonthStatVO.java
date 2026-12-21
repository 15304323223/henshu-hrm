package cn.hengshu.hrm.module.attendance.controller.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AttendanceMonthStatVO {

    private Long employeeId;

    private int year;

    private int month;

    /** 有打卡记录的天数 */
    private long clockDays;

    /** 打卡总次数 */
    private long clockCount;

    private LocalDateTime firstClockTime;

    private LocalDateTime lastClockTime;
}