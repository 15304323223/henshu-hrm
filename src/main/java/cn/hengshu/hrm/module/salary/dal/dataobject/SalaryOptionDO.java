package cn.hengshu.hrm.module.salary.dal.dataobject;

import cn.hengshu.hrm.framework.mybatis.BaseDO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("hrm_salary_option")
public class SalaryOptionDO extends BaseDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    @NotNull(message = "薪资项编码不能为空")
    private Integer code;

    @NotBlank(message = "薪资项名称不能为空")
    private String name;

    /** 1 固定，2 浮动，3 扣款 */
    private Integer type;

    private Boolean taxEnabled;

    private Boolean enabled;

    private Integer sort;
}