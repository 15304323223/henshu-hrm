package cn.hengshu.hrm.module.auth.controller.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginRespVO {

    private String token;

    private long expireSeconds;

    private Long userId;

    private String username;

    private String nickname;
}