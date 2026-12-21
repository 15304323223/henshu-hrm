package cn.hengshu.hrm.module.dept.service;

import cn.hengshu.hrm.framework.exception.CommonResultCode;
import cn.hengshu.hrm.framework.exception.ServiceException;
import cn.hengshu.hrm.module.dept.dal.dataobject.DeptDO;
import cn.hengshu.hrm.module.dept.dal.mysql.DeptMapper;
import cn.hengshu.hrm.module.employee.dal.dataobject.EmployeeDO;
import cn.hengshu.hrm.module.employee.dal.mysql.EmployeeMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 部门服务。删除前做两层校验：有子部门、有在职员工都不允许删。
 */
@Service
public class DeptService {

    private final DeptMapper deptMapper;
    private final EmployeeMapper employeeMapper;

    public DeptService(DeptMapper deptMapper, EmployeeMapper employeeMapper) {
        this.deptMapper = deptMapper;
        this.employeeMapper = employeeMapper;
    }

    public Long createDept(DeptDO dept) {
        validateParent(dept.getParentId(), null);
        dept.setId(null);
        deptMapper.insert(dept);
        return dept.getId();
    }

    public void updateDept(DeptDO dept) {
        if (dept.getId() == null) {
            throw new ServiceException(CommonResultCode.BAD_REQUEST, "部门 ID 不能为空");
        }
        getDept(dept.getId());
        validateParent(dept.getParentId(), dept.getId());
        deptMapper.updateById(dept);
    }

    public void deleteDept(Long id) {
        getDept(id);
        Long children = deptMapper.selectCount(new LambdaQueryWrapper<DeptDO>()
                .eq(DeptDO::getParentId, id));
        if (children > 0) {
            throw new ServiceException(CommonResultCode.DEPT_HAS_CHILDREN, "该部门下还有子部门，无法删除");
        }
        Long employees = employeeMapper.selectCount(new LambdaQueryWrapper<EmployeeDO>()
                .eq(EmployeeDO::getDeptId, id)
                .eq(EmployeeDO::getStatus, 1));
        if (employees > 0) {
            throw new ServiceException(CommonResultCode.DEPT_HAS_EMPLOYEE, "该部门下还有在职员工，请先调整员工部门");
        }
        deptMapper.deleteById(id);
    }

    public DeptDO getDept(Long id) {
        DeptDO dept = deptMapper.selectById(id);
        if (dept == null) {
            throw new ServiceException(CommonResultCode.DEPT_NOT_EXISTS, "部门不存在");
        }
        return dept;
    }

    public List<DeptDO> listAll() {
        return deptMapper.selectList(new LambdaQueryWrapper<DeptDO>()
                .orderByAsc(DeptDO::getParentId)
                .orderByAsc(DeptDO::getSort));
    }

    /**
     * 父部门校验：不能指向自己，也不能把自己的子部门设为父部门（否则形成环，树渲染会无限递归）。
     */
    private void validateParent(Long parentId, Long selfId) {
        if (parentId == null || parentId == 0L) {
            return;
        }
        if (Objects.equals(parentId, selfId)) {
            throw new ServiceException(CommonResultCode.DEPT_PARENT_ERROR, "上级部门不能是自己");
        }
        DeptDO parent = deptMapper.selectById(parentId);
        if (parent == null) {
            throw new ServiceException(CommonResultCode.DEPT_PARENT_ERROR, "上级部门不存在");
        }
        Long cursor = parent.getParentId();
        int guard = 0;
        while (cursor != null && cursor != 0L && guard++ < 100) {
            if (Objects.equals(cursor, selfId)) {
                throw new ServiceException(CommonResultCode.DEPT_PARENT_ERROR, "不能把下级部门设为上级部门");
            }
            DeptDO node = deptMapper.selectById(cursor);
            if (node == null) {
                break;
            }
            cursor = node.getParentId();
        }
    }
}