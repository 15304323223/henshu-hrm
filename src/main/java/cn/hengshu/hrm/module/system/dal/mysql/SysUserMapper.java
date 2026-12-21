package cn.hengshu.hrm.module.system.dal.mysql;

import cn.hengshu.hrm.module.system.dal.dataobject.SysUserDO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUserDO> {
}