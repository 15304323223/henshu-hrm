package cn.hengshu.hrm.module.performance.dal.mysql;

import cn.hengshu.hrm.module.performance.dal.dataobject.PerformanceQuotaDO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PerformanceQuotaMapper extends BaseMapper<PerformanceQuotaDO> {
}