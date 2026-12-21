package cn.hengshu.hrm.module.system.dal.dataobject;

import cn.hengshu.hrm.framework.mybatis.BaseDO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUserDO extends BaseDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    /** BCrypt 密码，永不出现在响应里 */
    private String password;

    private String nickname;

    /** 0 正常，1 停用 */
    private Integer status;
}