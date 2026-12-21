package cn.hengshu.hrm.module.employee.dal.mysql;

import cn.hengshu.hrm.module.employee.dal.dataobject.EmployeeDO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EmployeeMapper extends BaseMapper<EmployeeDO> {
}