package cn.hengshu.hrm.module.dept.dal.dataobject;

import cn.hengshu.hrm.framework.mybatis.BaseDO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("hrm_dept")
public class DeptDO extends BaseDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 父部门 ID，0 表示根节点 */
    private Long parentId;

    @NotBlank(message = "部门名称不能为空")
    private String name;

    private Long leaderEmployeeId;

    private Integer sort;

    /** 0 启用，1 停用 */
    private Integer status;
}