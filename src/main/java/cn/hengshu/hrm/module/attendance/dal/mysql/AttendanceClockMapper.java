package cn.hengshu.hrm.module.attendance.dal.mysql;

import cn.hengshu.hrm.module.attendance.dal.dataobject.AttendanceClockDO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AttendanceClockMapper extends BaseMapper<AttendanceClockDO> {
}