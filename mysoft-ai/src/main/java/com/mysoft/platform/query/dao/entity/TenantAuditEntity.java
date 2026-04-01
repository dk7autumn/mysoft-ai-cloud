package com.mysoft.platform.query.dao.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Getter;
import lombok.Setter;

/**
 * 租户审计实体类
 */
@Getter
@Setter
public class TenantAuditEntity extends BaseAuditEntity {

    @TableField(value = "tenant_id", fill = FieldFill.INSERT)
    private String tenantId;

    public static void setEntityProperty(TenantAuditEntity target, TenantAuditEntity source) {
        if (null == source) {
            return;
        }
        BaseAuditEntity.setEntityProperty(target, source);
        target.setTenantId(source.getTenantId());
    }

}

