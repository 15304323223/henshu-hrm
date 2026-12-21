package cn.hengshu.hrm.module.auth.service;

import cn.hengshu.hrm.framework.exception.CommonResultCode;
import cn.hengshu.hrm.framework.exception.ServiceException;
import cn.hengshu.hrm.framework.security.JwtTokenProvider;
import cn.hengshu.hrm.framework.security.LoginUser;
import cn.hengshu.hrm.module.auth.controller.vo.LoginReqVO;
import cn.hengshu.hrm.module.auth.controller.vo.LoginRespVO;
import cn.hengshu.hrm.module.system.dal.dataobject.SysUserDO;
import cn.hengshu.hrm.module.system.dal.mysql.SysUserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 登录服务：账号密码校验 + 签发 JWT。
 */
@Service
public class AuthService {

    private final SysUserMapper sysUserMapper;
    private final JwtTokenProvider tokenProvider;
    private final PasswordEncoder passwordEncoder;

    public AuthService(SysUserMapper sysUserMapper, JwtTokenProvider tokenProvider,
                       PasswordEncoder passwordEncoder) {
        this.sysUserMapper = sysUserMapper;
        this.tokenProvider = tokenProvider;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginRespVO login(LoginReqVO reqVO) {
        SysUserDO user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUserDO>()
                .eq(SysUserDO::getUsername, reqVO.getUsername())
                .last("limit 1"));
        // 账号不存在与密码错误返回同一提示，避免被用来枚举账号
        if (user == null || !passwordEncoder.matches(reqVO.getPassword(), user.getPassword())) {
            throw new ServiceException(CommonResultCode.AUTH_LOGIN_FAILED, "账号或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() != 0) {
            throw new ServiceException(CommonResultCode.AUTH_LOGIN_FAILED, "账号已被停用，请联系管理员");
        }
        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), user.getNickname());
        String token = tokenProvider.generateToken(loginUser);
        return new LoginRespVO(token, tokenProvider.getExpireSeconds(),
                user.getId(), user.getUsername(), user.getNickname());
    }

    public PasswordEncoder getPasswordEncoder() {
        return passwordEncoder;
    }
}