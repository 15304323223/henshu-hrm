package cn.hengshu.hrm.module.auth.service;

import cn.hengshu.hrm.framework.security.HrmProperties;
import cn.hengshu.hrm.module.system.dal.dataobject.SysUserDO;
import cn.hengshu.hrm.module.system.dal.mysql.SysUserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 把初始化脚本里占位密码 'INIT' 的账号改成 BCrypt 密文。
 * 这样仓库里不需要出现任何人工生成的密码哈希，也不会把明文密码写进 SQL。
 */
@Component
@Slf4j
public class InitPasswordRunner implements CommandLineRunner {

    private static final String PLACEHOLDER = "INIT";

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final HrmProperties properties;

    public InitPasswordRunner(SysUserMapper sysUserMapper, PasswordEncoder passwordEncoder,
                              HrmProperties properties) {
        this.sysUserMapper = sysUserMapper;
        this.passwordEncoder = passwordEncoder;
        this.properties = properties;
    }

    @Override
    public void run(String... args) {
        List<SysUserDO> users = sysUserMapper.selectList(new LambdaQueryWrapper<SysUserDO>()
                .eq(SysUserDO::getPassword, PLACEHOLDER));
        if (users.isEmpty()) {
            return;
        }
        String encoded = passwordEncoder.encode(properties.getDemo().getAdminPassword());
        for (SysUserDO user : users) {
            SysUserDO update = new SysUserDO();
            update.setId(user.getId());
            update.setPassword(encoded);
            sysUserMapper.updateById(update);
            log.info("[InitPasswordRunner] 账号 {} 的初始密码已写入（默认 {}），请登录后立即修改",
                    user.getUsername(), properties.getDemo().getAdminPassword());
        }
    }
}