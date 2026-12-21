package cn.hengshu.hrm.module.performance.dal.dataobject;

import cn.hengshu.hrm.framework.mybatis.BaseDO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("hrm_performance_assessment")
public class PerformanceAssessmentDO extends BaseDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    /** 列名不叫 year：year/month 是 MySQL 关键字，MyBatis-Plus 生成的 SQL 不会自动加反引号 */
    private Integer assessYear;

    private Integer assessMonth;

    private Long employeeId;

    /** 0 草稿，1 已自评，2 已复核 */
    private Integer status;

    private BigDecimal selfScore;

    private BigDecimal reviewerScore;

    private BigDecimal finalScore;

    private String comment;

    private LocalDateTime submitTime;
}