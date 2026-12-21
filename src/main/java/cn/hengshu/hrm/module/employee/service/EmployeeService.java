package cn.hengshu.hrm.module.employee.service;

import cn.hengshu.hrm.framework.common.PageResult;
import cn.hengshu.hrm.framework.exception.CommonResultCode;
import cn.hengshu.hrm.framework.exception.ServiceException;
import cn.hengshu.hrm.module.dept.dal.mysql.DeptMapper;
import cn.hengshu.hrm.module.employee.controller.vo.EmployeePageReqVO;
import cn.hengshu.hrm.module.employee.dal.dataobject.EmployeeDO;
import cn.hengshu.hrm.module.employee.dal.mysql.EmployeeMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;

/**
 * 员工服务。
 * 工号唯一 + 部门存在性校验 + 乐观锁更新，是本模块的三条硬约束。
 */
@Service
public class EmployeeService {

    private final EmployeeMapper employeeMapper;
    private final DeptMapper deptMapper;

    public EmployeeService(EmployeeMapper employeeMapper, DeptMapper deptMapper) {
        this.employeeMapper = employeeMapper;
        this.deptMapper = deptMapper;
    }

    @Transactional(rollbackFor = Exception.class)
    public Long createEmployee(EmployeeDO employee) {
        validateEmployeeNoUnique(null, employee.getEmployeeNo());
        validateDeptExists(employee.getDeptId());
        employee.setId(null);
        employee.setStatus(employee.getStatus() == null ? 1 : employee.getStatus());
        employee.setVersion(0);
        employeeMapper.insert(employee);
        return employee.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateEmployee(EmployeeDO employee) {
        EmployeeDO existing = getEmployee(employee.getId());
        validateEmployeeNoUnique(employee.getId(), employee.getEmployeeNo());
        validateDeptExists(employee.getDeptId());
        // 前端没带版本号时用库里的值，带了就以库里的为准做对比
        employee.setVersion(existing.getVersion());
        int rows = employeeMapper.updateById(employee);
        if (rows == 0) {
            throw new ServiceException(CommonResultCode.BAD_REQUEST, "该员工信息已被其他人修改，请刷新后重试");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteEmployee(Long id) {
        getEmployee(id);
        employeeMapper.deleteById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void resign(Long id) {
        EmployeeDO employee = getEmployee(id);
        if (Objects.equals(employee.getStatus(), 2)) {
            throw new ServiceException(CommonResultCode.EMPLOYEE_STATUS_INVALID, "该员工已是离职状态");
        }
        EmployeeDO update = new EmployeeDO();
        update.setId(id);
        update.setStatus(2);
        update.setVersion(employee.getVersion());
        if (employeeMapper.updateById(update) == 0) {
            throw new ServiceException(CommonResultCode.BAD_REQUEST, "该员工信息已被其他人修改，请刷新后重试");
        }
    }

    public EmployeeDO getEmployee(Long id) {
        if (id == null) {
            throw new ServiceException(CommonResultCode.BAD_REQUEST, "员工 ID 不能为空");
        }
        EmployeeDO employee = employeeMapper.selectById(id);
        if (employee == null) {
            throw new ServiceException(CommonResultCode.EMPLOYEE_NOT_EXISTS, "员工不存在");
        }
        return employee;
    }

    public PageResult<EmployeeDO> pageEmployee(EmployeePageReqVO reqVO) {
        LambdaQueryWrapper<EmployeeDO> wrapper = new LambdaQueryWrapper<EmployeeDO>()
                .like(StringUtils.hasText(reqVO.getName()), EmployeeDO::getName, reqVO.getName())
                .eq(StringUtils.hasText(reqVO.getEmployeeNo()), EmployeeDO::getEmployeeNo, reqVO.getEmployeeNo())
                .eq(reqVO.getDeptId() != null, EmployeeDO::getDeptId, reqVO.getDeptId())
                .eq(reqVO.getStatus() != null, EmployeeDO::getStatus, reqVO.getStatus())
                .orderByDesc(EmployeeDO::getId);
        Page<EmployeeDO> page = employeeMapper.selectPage(reqVO.toPage(), wrapper);
        return PageResult.of(page);
    }

    public List<EmployeeDO> listAll() {
        return employeeMapper.selectList(new LambdaQueryWrapper<EmployeeDO>()
                .orderByAsc(EmployeeDO::getDeptId)
                .orderByAsc(EmployeeDO::getEmployeeNo));
    }

    private void validateEmployeeNoUnique(Long id, String employeeNo) {
        if (!StringUtils.hasText(employeeNo)) {
            return;
        }
        EmployeeDO exists = employeeMapper.selectOne(new LambdaQueryWrapper<EmployeeDO>()
                .eq(EmployeeDO::getEmployeeNo, employeeNo)
                .last("limit 1"));
        if (exists != null && !Objects.equals(exists.getId(), id)) {
            throw new ServiceException(CommonResultCode.EMPLOYEE_NO_DUPLICATE, "工号已存在：" + employeeNo);
        }
    }

    private void validateDeptExists(Long deptId) {
        if (deptId == null) {
            return;
        }
        if (deptMapper.selectById(deptId) == null) {
            throw new ServiceException(CommonResultCode.DEPT_NOT_EXISTS, "所属部门不存在");
        }
    }
}