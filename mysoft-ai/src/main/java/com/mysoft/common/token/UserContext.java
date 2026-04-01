package com.mysoft.common.token;

import lombok.Getter;
import lombok.Setter;

import java.util.Objects;
import java.util.Optional;

/**
 * UserContext：基于上下文获取userId、tenantId
 *
 * @author ququ
 * @since 2025-06-10
 */
public class UserContext {

    private UserContext() {
    }

    private static final ThreadLocal<User> USER_HOLDER = new ThreadLocal<>();

    public static void set(String userId, String tenantId) {
        User user = new User();
        user.setUserId(Objects.requireNonNull(userId, "userId不能为null"));
        user.setTenantId(Objects.requireNonNull(tenantId, "tenantId不能为null"));
        USER_HOLDER.set(user);
    }

    public static void setUserId(String userId) {
        User user = Optional.ofNullable(USER_HOLDER.get()).orElse(new User());
        user.setUserId(Objects.requireNonNull(userId, "userId不能为null"));
        USER_HOLDER.set(user);
    }

    public static void setTenantId(String tenantId) {
        User user = Optional.ofNullable(USER_HOLDER.get()).orElse(new User());
        user.setTenantId(Objects.requireNonNull(tenantId, "tenantId不能为null"));
        USER_HOLDER.set(user);
    }

    public static void setToken(String token){
        User user = Optional.ofNullable(USER_HOLDER.get()).orElse(new User());
        user.setToken(Objects.requireNonNull(token, "userId不能为null"));
        USER_HOLDER.set(user);
    }

    public static void clear() {
        USER_HOLDER.remove();
    }

    @Getter
    @Setter
    private static final class User {
        private String userId;
        private String tenantId;
        private String token;
    }

    public static String getUserId() {
        User user = USER_HOLDER.get();
        if (user == null) {
            throw new IllegalStateException("User context not initialized");
        }
        return user.getUserId();
    }

    public static String getTenantId() {
        User user = USER_HOLDER.get();
        if (user == null) {
            throw new IllegalStateException("User context not initialized");
        }
        return user.getTenantId();
    }

    public static String getToken() {
        User user = USER_HOLDER.get();
        if (user == null) {
            throw new IllegalStateException("User context not initialized");
        }
        return user.getToken();
    }

}
