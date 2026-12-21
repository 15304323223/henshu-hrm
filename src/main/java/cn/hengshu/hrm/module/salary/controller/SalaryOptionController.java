package cn.hengshu.hrm.module.salary.controller;

import cn.hengshu.hrm.framework.common.CommonResult;
import cn.hengshu.hrm.module.salary.dal.dataobject.SalaryOptionDO;
import cn.hengshu.hrm.module.salary.service.SalaryOptionService;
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

@Tag(name = "薪资管理")
@RestController
@RequestMapping("/salary/option")
public class SalaryOptionController {

    private final SalaryOptionService salaryOptionService;

    public SalaryOptionController(SalaryOptionService salaryOptionService) {
        this.salaryOptionService = salaryOptionService;
    }

    @PostMapping("/create")
    @Operation(summary = "新增薪资项")
    public CommonResult<Long> create(@Valid @RequestBody SalaryOptionDO option) {
        return CommonResult.success(salaryOptionService.create(option));
    }

    @PutMapping("/update")
    @Operation(summary = "修改薪资项")
    public CommonResult<Boolean> update(@Valid @RequestBody SalaryOptionDO option) {
        salaryOptionService.update(option);
        return CommonResult.success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除薪资项")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        salaryOptionService.delete(id);
        return CommonResult.success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取薪资项")
    public CommonResult<SalaryOptionDO> get(@RequestParam("id") Long id) {
        return CommonResult.success(salaryOptionService.get(id));
    }

    @GetMapping("/list")
    @Operation(summary = "薪资项列表")
    public CommonResult<List<SalaryOptionDO>> list() {
        return CommonResult.success(salaryOptionService.listAll());
    }
}