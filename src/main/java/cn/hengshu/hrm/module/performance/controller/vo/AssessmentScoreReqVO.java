package cn.hengshu.hrm.module.performance.controller.vo;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 打分入参：自评与复核共用，由 Controller 决定写入哪一列。
 */
@Data
public class AssessmentScoreReqVO {

    @NotNull(message = "考核单 ID 不能为空")
    private Long assessmentId;

    @Valid
    @NotEmpty(message = "打分明细不能为空")
    private List<QuotaScoreItem> quotas;

    private String comment;

    @Data
    public static class QuotaScoreItem {

        @NotNull(message = "指标 ID 不能为空")
        private Long quotaId;

        @NotNull(message = "得分不能为空")
        @DecimalMin(value = "0", message = "得分不能小于 0")
        @DecimalMax(value = "100", message = "得分不能大于 100")
        private BigDecimal score;
    }
}