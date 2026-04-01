package com.mysoft.ai.interceptor;


import com.mysoft.common.core.util.ObjectUtils;
import com.mysoft.common.token.UserContext;
import com.mysoft.platform.exception.PlatformException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.concurrent.TimeUnit;

/**
 * @author wgq
 * @since 2026/3/11 15:14
 */
@Component
@Slf4j
@AllArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) throws Exception {
        String requestURI = request.getRequestURI();
        String tokenHeader = request.getHeader("Authorization");
        String tokenParam = request.getParameter("token");

        String token = null;
        if (!ObjectUtils.isBlank(tokenHeader)) {
            token = tokenHeader;
        } else if (!ObjectUtils.isBlank(tokenParam)) {
            token = tokenParam;
        }

        if (ObjectUtils.isBlank(token)) {
            log.warn("Token不存在，请求被拦截: {}", requestURI);
            throw new PlatformException(HttpServletResponse.SC_UNAUTHORIZED, "未登录或token已过期");
        }

        try {
            // 验证token并获取用户ID
            String userId = validateToken(token);
            if (userId == null) {
                log.warn("Token无效，请求被拦截: {}, token: {}", requestURI, token);
                throw new PlatformException(HttpServletResponse.SC_UNAUTHORIZED, "token无效或已过期");
            }
            UserContext.setUserId(userId);
            UserContext.setToken(token);

            log.info("用户认证成功 - userId: {}, URI: {}", userId, requestURI);
            //更新token过期时间（续期）
            refreshTokenExpire(token, userId);

            return true;

        } catch (Exception e) {
            log.error("认证过程发生异常: {}", e.getMessage(), e);
            throw new PlatformException(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "认证服务异常");
        }
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler, Exception ex) {
        UserContext.clear();
    }

    /**
     * 验证token有效性
     */
    private String validateToken(String token) {
        String tokenKey = "token:" + token;
        Object userIdObj = redisTemplate.opsForValue().get(tokenKey);
        if (userIdObj != null) {
            return userIdObj.toString();
        }
        return null;
    }

    private void refreshTokenExpire(String token, String userId) {
        try {
            String tokenKey = "token:" + token;
            Long expire = redisTemplate.getExpire(tokenKey, TimeUnit.MINUTES);
            if (expire != null && expire < 10) {
                redisTemplate.expire(tokenKey, 30, TimeUnit.MINUTES);
                redisTemplate.expire("user:token:" + userId, 30, TimeUnit.MINUTES);
                log.debug("Token过期时间已刷新 - userId: {}", userId);
            }
        } catch (Exception e) {
            log.error("刷新token过期时间失败: {}", e.getMessage());
        }
    }
}
