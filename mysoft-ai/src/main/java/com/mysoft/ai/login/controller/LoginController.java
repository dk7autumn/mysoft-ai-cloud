package com.mysoft.ai.login.controller;


import com.mysoft.ai.login.domain.model.UserLoginModel;
import com.mysoft.ai.login.domain.vo.UserLoginVO;
import com.mysoft.ai.login.service.api.LoginService;
import com.mysoft.platform.web.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

/**
 * @author wgq
 * @since 2026/3/11 14:40
 */
@Slf4j
@Tag(name = "Platform-用户登录接口", description = "Platform-用户登录接口")
@RestController
public class LoginController {

    @Resource
    private LoginService loginService;

    @Operation(summary = "用户登录", description = "用户登录")
    @PostMapping("/login")
    public Result<?> login(@Valid @RequestBody UserLoginVO loginVO) {
        UserLoginModel login = loginService.login(loginVO);
        return Result.ok(login);
    }


    @Operation(summary = "第三方用户登录", description = "第三方用户登录")
    @GetMapping("/ssoLogin")
    public RedirectView ssoLogin(@RequestParam String userCode, @RequestParam String password, HttpSession session) {
        UserLoginVO loginVO = new UserLoginVO();
        loginVO.setUserCode(userCode);
        loginVO.setPassword(password);
        UserLoginModel login = loginService.login(loginVO);
        login.setRedirectUrl("http://203.2.165.249:8088/ai/#");
        RedirectView redirectView = new RedirectView();
        redirectView.setUrl(login.getRedirectUrl());
        session.setAttribute("token",login.getToken());
        session.setAttribute("userId",login.getId());
        session.setAttribute("userName",login.getUsername());
        session.setAttribute("userCode",login.getUserCode());
        session.setAttribute("phone",login.getPhone());
        session.setAttribute("isAdmin",login.getIsAdmin());
        return redirectView;
    }

    @Operation(summary = "用户登出", description = "用户登出")
    @PostMapping("/logout")
    public Result<?> logout(HttpServletRequest request) {
        loginService.logout(request);
        return Result.ok(null);
    }
}
