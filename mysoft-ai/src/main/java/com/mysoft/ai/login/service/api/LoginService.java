package com.mysoft.ai.login.service.api;


import com.mysoft.ai.login.domain.model.UserLoginModel;
import com.mysoft.ai.login.domain.vo.UserLoginVO;
import jakarta.servlet.http.HttpServletRequest;

/**
 * @author wgq
 * @since 2026/3/11 14:48
 */
public interface LoginService {

    /**
     * 登录.
     */
    UserLoginModel login(UserLoginVO loginVO);

    /**
     * 登出
     */
    void logout(HttpServletRequest request);
}
