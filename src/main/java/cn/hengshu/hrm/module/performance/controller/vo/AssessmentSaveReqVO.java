package cn.hengshu.hrm.module.performance.controller.vo;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class AssessmentSaveReqVO {

    @NotBlank(message = "考核名称不能为空")
    private String name;

    @NotNull(message = "考核年度不能为空")
    private Integer assessYear;

    @NotNull(message = "考核月份不能为空")
    private Integer assessMonth;

    @NotNull(message = "被考核员工不能为空")
    private Long employeeId;

    @Valid
    @NotEmpty(message = "考核指标不能为空")
    private List<QuotaItem> quotas;

    @Data
    public static class QuotaItem {

        @NotBlank(message = "指标名称不能为空")
        private String name;

        @NotNull(message = "指标权重不能为空")
        @DecimalMin(value = "0.01", message = "指标权重必须大于 0")
        @DecimalMax(value = "100", message = "单个指标权重不能超过 100")
        private BigDecimal weight;

        /** 1 量化，2 定性 */
        private Integer scoreType;

        private String targetValue;
    }
}