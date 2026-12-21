package cn.hengshu.hrm.module.dept.controller;

import cn.hengshu.hrm.framework.common.CommonResult;
import cn.hengshu.hrm.module.dept.dal.dataobject.DeptDO;
import cn.hengshu.hrm.module.dept.service.DeptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "部门管理")
@RestController
@RequestMapping("/dept")
public class DeptController {

    private final DeptService deptService;

    public DeptController(DeptService deptService) {
        this.deptService = deptService;
    }

    @PostMapping("/create")
    @Operation(summary = "新增部门")
    public CommonResult<Long> create(@Valid @RequestBody DeptDO dept) {
        return CommonResult.success(deptService.createDept(dept));
    }

    @PutMapping("/update")
    @Operation(summary = "修改部门")
    public CommonResult<Boolean> update(@Valid @RequestBody DeptDO dept) {
        deptService.updateDept(dept);
        return CommonResult.success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除部门", description = "存在子部门或在职员工时不允许删除")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        deptService.deleteDept(id);
        return CommonResult.success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取部门")
    public CommonResult<DeptDO> get(@RequestParam("id") Long id) {
        return CommonResult.success(deptService.getDept(id));
    }

    @GetMapping("/list")
    @Operation(summary = "部门列表（平铺，前端按 parentId 组树）")
    public CommonResult<List<DeptDO>> list() {
        return CommonResult.success(deptService.listAll());
    }
}