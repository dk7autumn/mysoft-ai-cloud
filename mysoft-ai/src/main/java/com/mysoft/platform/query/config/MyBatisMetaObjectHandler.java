package com.mysoft.platform.query.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.mysoft.common.token.UserContext;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * MyBatisMetaObjectHandler
 *
 * @author ququ
 * @since 2026-01-10
 */
@Component
public class MyBatisMetaObjectHandler implements MetaObjectHandler {

    private static final String CREATE_DATE = "createDate";
    private static final String CREATE_USER_ID = "createUserId";
    private static final String MODIFY_DATE = "modifyDate";
    private static final String MODIFY_USER_ID = "modifyUserId";
    private static final String RULE_USER_ID = "ruleUserId";
    private static final String TENANT_ID = "tenantId";
    private static final String DELETE_MARK = "deleteMark";
    private static final String ENABLED_MARK = "enabledMark";

    @Override
    public void insertFill(MetaObject metaObject) {
        String userId = UserContext.getUserId();
        String tenantId = UserContext.getTenantId();
        // 创建时间
        if (metaObject.hasSetter(CREATE_DATE) && null == this.getFieldValByName(CREATE_DATE, metaObject)) {
            this.strictInsertFill(metaObject, CREATE_DATE, LocalDateTime.class, LocalDateTime.now());
        }
        // 创建人
        if (metaObject.hasSetter(CREATE_USER_ID) && null == this.getFieldValByName(CREATE_USER_ID, metaObject)) {
            this.setFieldValByName(CREATE_USER_ID, userId, metaObject);
        }
        // 修改时间
        if (metaObject.hasSetter(MODIFY_DATE) && null == this.getFieldValByName(MODIFY_DATE, metaObject)) {
            this.strictInsertFill(metaObject, MODIFY_DATE, LocalDateTime.class, LocalDateTime.now());
        }
        // 修改人
        if (metaObject.hasSetter(MODIFY_USER_ID) && null == this.getFieldValByName(MODIFY_USER_ID, metaObject)) {
            this.setFieldValByName(MODIFY_USER_ID, userId, metaObject);
        }
        // 权限规则用户
        if (metaObject.hasSetter(RULE_USER_ID) && null == this.getFieldValByName(RULE_USER_ID, metaObject)) {
            this.setFieldValByName(RULE_USER_ID, userId, metaObject);
        }
        // 删除标记
        if (metaObject.hasSetter(DELETE_MARK) && null == this.getFieldValByName(DELETE_MARK, metaObject)) {
            this.setFieldValByName(DELETE_MARK, 0, metaObject);
        }
        // 启用状态
        if (metaObject.hasSetter(ENABLED_MARK) && null == this.getFieldValByName(ENABLED_MARK, metaObject)) {
            this.setFieldValByName(ENABLED_MARK, 1, metaObject);
        }
        // 设置租户id
        if (metaObject.hasSetter(TENANT_ID) && null == this.getFieldValByName(TENANT_ID, metaObject)) {
            this.setFieldValByName(TENANT_ID, tenantId, metaObject);
        }
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        if (metaObject.hasSetter(MODIFY_DATE)) {
            this.setFieldValByName(MODIFY_DATE, LocalDateTime.now(), metaObject);
        }
        if (metaObject.hasSetter(MODIFY_USER_ID)) {
            this.setFieldValByName(MODIFY_USER_ID, UserContext.getUserId(), metaObject);
        }
    }

}
