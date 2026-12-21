package cn.hengshu.hrm.module.auth.controller;

import cn.hengshu.hrm.framework.common.CommonResult;
import cn.hengshu.hrm.framework.security.LoginUser;
import cn.hengshu.hrm.framework.security.LoginUserContext;
import cn.hengshu.hrm.module.auth.controller.vo.LoginReqVO;
import cn.hengshu.hrm.module.auth.controller.vo.LoginRespVO;
import cn.hengshu.hrm.module.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "认证")
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "登录", description = "返回 JWT，后续请求放在 Authorization 请求头（可带 Bearer 前缀）")
    public CommonResult<LoginRespVO> login(@Valid @RequestBody LoginReqVO reqVO) {
        return CommonResult.success(authService.login(reqVO));
    }

    @GetMapping("/profile")
    @Operation(summary = "当前登录用户")
    public CommonResult<LoginUser> profile() {
        return CommonResult.success(LoginUserContext.get());
    }
}