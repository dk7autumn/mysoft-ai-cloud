package com.mysoft.platform.query;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mysoft.common.token.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;

/**
 * 通用扩展 mybatis-plus动态查询条件
 *
 * @author quyw
 * @since 2026/01/28
 */
@Slf4j
public class CustomQueryWrapper {

    private CustomQueryWrapper() {
    }

    /**
     * 添加 tenantId 条件
     *
     * @return QueryWrapper<T>
     */
    public static <T> QueryWrapper<T> tenant() {
        QueryWrapper<T> wrapper = new QueryWrapper<>();
        return tenant(wrapper);
    }

    public static <T> LambdaQueryWrapper<T> tenantLambda() {
        LambdaQueryWrapper<T> wrapper = new LambdaQueryWrapper<>();
        return tenantLambda(wrapper);
    }

    /**
     * 添加 tenantId 条件
     *
     * @param <T> wrapper
     * @return QueryWrapper<T>
     */
    public static <T> QueryWrapper<T> tenant(QueryWrapper<T> wrapper) {
        Class<T> entityClass = wrapper.getEntityClass();
        if (null == entityClass) {
            return wrapper;
        }
        // 可以正常获取继承的属性
        Field tenantIdField = ReflectionUtils.findField(entityClass, "tenantId");
        if (null != tenantIdField) {
            String tenantId = UserContext.getTenantId();
            if (tenantId == null) {
                throw new IllegalArgumentException("tenantId is null");
            }
            wrapper.eq("tenant_id", tenantId);
        }
        return wrapper;
    }

    public static <T> LambdaQueryWrapper<T> tenantLambda(LambdaQueryWrapper<T> wrapper) {
        Class<T> entityClass = wrapper.getEntityClass();
        if (null == entityClass) {
            return wrapper;
        }
        // 可以正常获取继承的属性
        Field tenantIdField = ReflectionUtils.findField(entityClass, "tenantId");
        if (null != tenantIdField) {
            String tenantId = UserContext.getTenantId();
            if (tenantId == null) {
                throw new IllegalArgumentException("tenantId is null");
            }
            wrapper.eq(t -> "tenant_id", tenantId);
        }
        return wrapper;
    }

}

