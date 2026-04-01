package com.mysoft.platform.query.dao.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Getter;
import lombok.Setter;

/**
 * 租户审计实体类，只有tenantId
 */
@Getter
@Setter
public class TenantSingleEntity extends IdEntity {

    @TableField(value = "tenant_id", fill = FieldFill.INSERT)
    private Long tenantId;

    public static void setEntityProperty(TenantSingleEntity target, TenantSingleEntity source) {
        if (null == source) {
            return;
        }

        IdEntity.setEntityProperty(target, source);
        target.setTenantId(source.getTenantId());
    }

}

