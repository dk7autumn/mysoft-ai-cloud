package com.mysoft.ai.login.domain.model;


import lombok.Getter;
import lombok.Setter;

/**
 * @author wgq
 * @since 2026/3/11 14:40
 */
@Getter
@Setter
public class UserLoginModel {
    private String id;
    private String username;
    private String userCode;
    private String phone;
    private String token;
    private Integer isAdmin;
    private String redirectUrl;
}
