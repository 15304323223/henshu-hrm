package cn.hengshu.hrm.module.attendance.service;

import cn.hengshu.hrm.framework.common.PageResult;
import cn.hengshu.hrm.framework.exception.CommonResultCode;
import cn.hengshu.hrm.framework.exception.ServiceException;
import cn.hengshu.hrm.module.attendance.controller.vo.AttendanceMonthStatVO;
import cn.hengshu.hrm.module.attendance.controller.vo.AttendancePageReqVO;
import cn.hengshu.hrm.module.attendance.controller.vo.ClockReqVO;
import cn.hengshu.hrm.module.attendance.dal.dataobject.AttendanceClockDO;
import cn.hengshu.hrm.module.attendance.dal.mysql.AttendanceClockMapper;
import cn.hengshu.hrm.module.employee.dal.mysql.EmployeeMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;

@Service
public class AttendanceService {

    private final AttendanceClockMapper clockMapper;
    private final EmployeeMapper employeeMapper;

    public AttendanceService(AttendanceClockMapper clockMapper, EmployeeMapper employeeMapper) {
        this.clockMapper = clockMapper;
        this.employeeMapper = employeeMapper;
    }

    @Transactional(rollbackFor = Exception.class)
    public Long clock(ClockReqVO reqVO) {
        if (employeeMapper.selectById(reqVO.getEmployeeId()) == null) {
            throw new ServiceException(CommonResultCode.EMPLOYEE_NOT_EXISTS, "员工不存在");
        }
        LocalDate today = LocalDate.now();
        LocalDateTime dayStart = today.atStartOfDay();
        LocalDateTime dayEnd = dayStart.plusDays(1);
        Long sameTypeCount = clockMapper.selectCount(new LambdaQueryWrapper<AttendanceClockDO>()
                .eq(AttendanceClockDO::getEmployeeId, reqVO.getEmployeeId())
                .eq(AttendanceClockDO::getType, reqVO.getType())
                .ge(AttendanceClockDO::getClockTime, dayStart)
                .lt(AttendanceClockDO::getClockTime, dayEnd));
        if (sameTypeCount != null && sameTypeCount > 0) {
            throw new ServiceException(CommonResultCode.ATTENDANCE_ALREADY_CLOCKED,
                    reqVO.getType() == 1 ? "今天已经打过上班卡了" : "今天已经打过下班卡了");
        }
        AttendanceClockDO record = new AttendanceClockDO();
        record.setEmployeeId(reqVO.getEmployeeId());
        record.setClockTime(LocalDateTime.now());
        record.setType(reqVO.getType());
        record.setSourceType(reqVO.getSourceType() == null ? 2 : reqVO.getSourceType());
        record.setAddress(reqVO.getAddress());
        record.setLongitude(reqVO.getLongitude());
        record.setLatitude(reqVO.getLatitude());
        record.setRemark(reqVO.getRemark());
        clockMapper.insert(record);
        return record.getId();
    }

    public PageResult<AttendanceClockDO> page(AttendancePageReqVO reqVO) {
        boolean byMonth = reqVO.getYear() != null && reqVO.getMonth() != null;
        LocalDateTime monthStart = byMonth ? monthStart(reqVO.getYear(), reqVO.getMonth()) : null;
        LambdaQueryWrapper<AttendanceClockDO> wrapper = new LambdaQueryWrapper<AttendanceClockDO>()
                .eq(reqVO.getEmployeeId() != null, AttendanceClockDO::getEmployeeId, reqVO.getEmployeeId())
                .ge(byMonth, AttendanceClockDO::getClockTime, monthStart)
                .lt(byMonth, AttendanceClockDO::getClockTime, byMonth ? monthStart.plusMonths(1) : null)
                .orderByDesc(AttendanceClockDO::getClockTime);
        Page<AttendanceClockDO> page = clockMapper.selectPage(reqVO.toPage(), wrapper);
        return PageResult.of(page);
    }

    public AttendanceMonthStatVO monthStat(Long employeeId, Integer year, Integer month) {
        if (employeeId == null || year == null || month == null) {
            throw new ServiceException(CommonResultCode.BAD_REQUEST, "员工 ID、年份、月份都不能为空");
        }
        if (month < 1 || month > 12) {
            throw new ServiceException(CommonResultCode.BAD_REQUEST, "月份必须在 1-12 之间");
        }
        LocalDateTime start = monthStart(year, month);
        List<AttendanceClockDO> records = clockMapper.selectList(new LambdaQueryWrapper<AttendanceClockDO>()
                .eq(AttendanceClockDO::getEmployeeId, employeeId)
                .ge(AttendanceClockDO::getClockTime, start)
                .lt(AttendanceClockDO::getClockTime, start.plusMonths(1)));

        AttendanceMonthStatVO stat = new AttendanceMonthStatVO();
        stat.setEmployeeId(employeeId);
        stat.setYear(year);
        stat.setMonth(month);
        stat.setClockCount(records.size());
        stat.setClockDays(records.stream().map(r -> r.getClockTime().toLocalDate()).distinct().count());
        records.stream().map(AttendanceClockDO::getClockTime).min(Comparator.naturalOrder())
                .ifPresent(stat::setFirstClockTime);
        records.stream().map(AttendanceClockDO::getClockTime).max(Comparator.naturalOrder())
                .ifPresent(stat::setLastClockTime);
        return stat;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteClock(Long id) {
        if (clockMapper.deleteById(id) == 0) {
            throw new ServiceException(CommonResultCode.NOT_FOUND, "打卡记录不存在");
        }
    }

    private LocalDateTime monthStart(int year, int month) {
        return YearMonth.of(year, month).atDay(1).atStartOfDay();
    }
}