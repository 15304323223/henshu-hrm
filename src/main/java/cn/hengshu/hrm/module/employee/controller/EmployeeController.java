package cn.hengshu.hrm.module.employee.controller;

import cn.hengshu.hrm.framework.common.CommonResult;
import cn.hengshu.hrm.framework.common.PageResult;
import cn.hengshu.hrm.module.employee.controller.vo.EmployeePageReqVO;
import cn.hengshu.hrm.module.employee.dal.dataobject.EmployeeDO;
import cn.hengshu.hrm.module.employee.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "员工管理")
@RestController
@RequestMapping("/employee")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping("/create")
    @Operation(summary = "新增员工")
    public CommonResult<Long> create(@Valid @RequestBody EmployeeDO employee) {
        return CommonResult.success(employeeService.createEmployee(employee));
    }

    @PutMapping("/update")
    @Operation(summary = "修改员工", description = "乐观锁：并发修改时会返回冲突提示")
    public CommonResult<Boolean> update(@Valid @RequestBody EmployeeDO employee) {
        employeeService.updateEmployee(employee);
        return CommonResult.success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除员工（逻辑删除）")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        employeeService.deleteEmployee(id);
        return CommonResult.success(true);
    }

    @PutMapping("/resign")
    @Operation(summary = "办理离职")
    public CommonResult<Boolean> resign(@RequestParam("id") Long id) {
        employeeService.resign(id);
        return CommonResult.success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取员工")
    public CommonResult<EmployeeDO> get(@RequestParam("id") Long id) {
        return CommonResult.success(employeeService.getEmployee(id));
    }

    @GetMapping("/page")
    @Operation(summary = "员工分页")
    public CommonResult<PageResult<EmployeeDO>> page(@ParameterObject EmployeePageReqVO reqVO) {
        return CommonResult.success(employeeService.pageEmployee(reqVO));
    }

    @GetMapping("/list-all")
    @Operation(summary = "员工全量列表（下拉框用）")
    public CommonResult<List<EmployeeDO>> listAll() {
        return CommonResult.success(employeeService.listAll());
    }
}