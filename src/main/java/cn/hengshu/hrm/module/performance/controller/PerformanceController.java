package cn.hengshu.hrm.module.performance.controller;

import cn.hengshu.hrm.framework.common.CommonResult;
import cn.hengshu.hrm.framework.common.PageParam;
import cn.hengshu.hrm.framework.common.PageResult;
import cn.hengshu.hrm.module.performance.controller.vo.AssessmentDetailVO;
import cn.hengshu.hrm.module.performance.controller.vo.AssessmentSaveReqVO;
import cn.hengshu.hrm.module.performance.controller.vo.AssessmentScoreReqVO;
import cn.hengshu.hrm.module.performance.dal.dataobject.PerformanceAssessmentDO;
import cn.hengshu.hrm.module.performance.service.PerformanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "绩效管理")
@RestController
@RequestMapping("/performance")
public class PerformanceController {

    private final PerformanceService performanceService;

    public PerformanceController(PerformanceService performanceService) {
        this.performanceService = performanceService;
    }

    @PostMapping("/create")
    @Operation(summary = "创建考核单", description = "指标权重合计必须为 100%")
    public CommonResult<Long> create(@Valid @RequestBody AssessmentSaveReqVO reqVO) {
        return CommonResult.success(performanceService.createAssessment(reqVO));
    }

    @GetMapping("/get")
    @Operation(summary = "考核单详情（含指标）")
    public CommonResult<AssessmentDetailVO> get(@RequestParam("id") Long id) {
        return CommonResult.success(performanceService.getDetail(id));
    }

    @GetMapping("/page")
    @Operation(summary = "考核单分页")
    public CommonResult<PageResult<PerformanceAssessmentDO>> page(@ParameterObject PageParam pageParam,
                                                                 @RequestParam(value = "employeeId", required = false) Long employeeId,
                                                                 @RequestParam(value = "assessYear", required = false) Integer assessYear) {
        return CommonResult.success(performanceService.page(pageParam, employeeId, assessYear));
    }

    @PostMapping("/submit-self-score")
    @Operation(summary = "提交自评")
    public CommonResult<Boolean> submitSelfScore(@Valid @RequestBody AssessmentScoreReqVO reqVO) {
        performanceService.submitSelfScore(reqVO);
        return CommonResult.success(true);
    }

    @PostMapping("/review")
    @Operation(summary = "复核打分", description = "复核后生成最终得分")
    public CommonResult<Boolean> review(@Valid @RequestBody AssessmentScoreReqVO reqVO) {
        performanceService.review(reqVO);
        return CommonResult.success(true);
    }
}