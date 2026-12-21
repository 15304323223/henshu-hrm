package cn.hengshu.hrm.module.attendance.controller;

import cn.hengshu.hrm.framework.common.CommonResult;
import cn.hengshu.hrm.framework.common.PageResult;
import cn.hengshu.hrm.module.attendance.controller.vo.AttendanceMonthStatVO;
import cn.hengshu.hrm.module.attendance.controller.vo.AttendancePageReqVO;
import cn.hengshu.hrm.module.attendance.controller.vo.ClockReqVO;
import cn.hengshu.hrm.module.attendance.dal.dataobject.AttendanceClockDO;
import cn.hengshu.hrm.module.attendance.service.AttendanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "考勤管理")
@RestController
@RequestMapping("/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping("/clock")
    @Operation(summary = "打卡", description = "同一天同一类型只能打一次卡")
    public CommonResult<Long> clock(@Valid @RequestBody ClockReqVO reqVO) {
        return CommonResult.success(attendanceService.clock(reqVO));
    }

    @GetMapping("/page")
    @Operation(summary = "打卡记录分页")
    public CommonResult<PageResult<AttendanceClockDO>> page(@ParameterObject AttendancePageReqVO reqVO) {
        return CommonResult.success(attendanceService.page(reqVO));
    }

    @GetMapping("/month-stat")
    @Operation(summary = "月考勤统计")
    public CommonResult<AttendanceMonthStatVO> monthStat(@RequestParam("employeeId") Long employeeId,
                                                        @RequestParam("year") Integer year,
                                                        @RequestParam("month") Integer month) {
        return CommonResult.success(attendanceService.monthStat(employeeId, year, month));
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除打卡记录")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        attendanceService.deleteClock(id);
        return CommonResult.success(true);
    }
}