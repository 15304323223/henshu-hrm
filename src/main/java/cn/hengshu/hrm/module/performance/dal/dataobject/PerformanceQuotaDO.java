package cn.hengshu.hrm.module.performance.dal.dataobject;

import cn.hengshu.hrm.framework.mybatis.BaseDO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("hrm_performance_quota")
public class PerformanceQuotaDO extends BaseDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long assessmentId;

    private String name;

    /** 权重（%），同一考核单内合计必须为 100 */
    private BigDecimal weight;

    /** 1 量化，2 定性 */
    private Integer scoreType;

    private String targetValue;

    private String actualValue;

    private BigDecimal selfScore;

    private BigDecimal reviewerScore;

    private BigDecimal finalScore;

    private Integer sort;
}