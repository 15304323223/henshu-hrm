package cn.hengshu.hrm.module.dept.dal.mysql;

import cn.hengshu.hrm.module.dept.dal.dataobject.DeptDO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DeptMapper extends BaseMapper<DeptDO> {
}