package cn.hengshu.hrm.module.employee.dal.dataobject;

import cn.hengshu.hrm.framework.mybatis.BaseDO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("hrm_employee")
public class EmployeeDO extends BaseDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    @NotBlank(message = "工号不能为空")
    @Pattern(regexp = "^[A-Za-z0-9_-]{2,32}$", message = "工号只能包含字母、数字、下划线和短横线，长度 2-32")
    private String employeeNo;

    @NotBlank(message = "姓名不能为空")
    private String name;

    /** 1 男，2 女 */
    @NotNull(message = "性别不能为空")
    private Integer gender;

    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String mobile;

    @Email(message = "邮箱格式不正确")
    private String email;

    private Long deptId;

    private String postName;

    private LocalDate hireDate;

    /** 1 在职，2 离职 */
    private Integer status;

    private String remark;

    /** 乐观锁版本号：更新时必须带上，防止并发覆盖 */
    @Version
    private Integer version;
}