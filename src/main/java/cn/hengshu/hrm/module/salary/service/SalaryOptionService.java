package cn.hengshu.hrm.module.salary.service;

import cn.hengshu.hrm.framework.exception.CommonResultCode;
import cn.hengshu.hrm.framework.exception.ServiceException;
import cn.hengshu.hrm.module.salary.dal.dataobject.SalaryOptionDO;
import cn.hengshu.hrm.module.salary.dal.mysql.SalaryOptionMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * 薪资项配置服务。同一租户（单租户部署下即全局）内 code 不可重复。
 */
@Service
public class SalaryOptionService {

    private final SalaryOptionMapper salaryOptionMapper;

    public SalaryOptionService(SalaryOptionMapper salaryOptionMapper) {
        this.salaryOptionMapper = salaryOptionMapper;
    }

    @Transactional(rollbackFor = Exception.class)
    public Long create(SalaryOptionDO option) {
        validateCodeUnique(null, option.getCode());
        option.setId(null);
        option.setTaxEnabled(option.getTaxEnabled() == null || option.getTaxEnabled());
        option.setEnabled(option.getEnabled() == null || option.getEnabled());
        salaryOptionMapper.insert(option);
        return option.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(SalaryOptionDO option) {
        get(option.getId());
        validateCodeUnique(option.getId(), option.getCode());
        salaryOptionMapper.updateById(option);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        get(id);
        salaryOptionMapper.deleteById(id);
    }

    public SalaryOptionDO get(Long id) {
        SalaryOptionDO option = salaryOptionMapper.selectById(id);
        if (option == null) {
            throw new ServiceException(CommonResultCode.SALARY_OPTION_NOT_EXISTS, "薪资项不存在");
        }
        return option;
    }

    public List<SalaryOptionDO> listAll() {
        return salaryOptionMapper.selectList(new LambdaQueryWrapper<SalaryOptionDO>()
                .orderByAsc(SalaryOptionDO::getSort)
                .orderByAsc(SalaryOptionDO::getCode));
    }

    private void validateCodeUnique(Long id, Integer code) {
        if (code == null) {
            return;
        }
        SalaryOptionDO exists = salaryOptionMapper.selectOne(new LambdaQueryWrapper<SalaryOptionDO>()
                .eq(SalaryOptionDO::getCode, code)
                .last("limit 1"));
        if (exists != null && !Objects.equals(exists.getId(), id)) {
            throw new ServiceException(CommonResultCode.SALARY_OPTION_CODE_DUPLICATE, "薪资项编码已存在：" + code);
        }
    }
}