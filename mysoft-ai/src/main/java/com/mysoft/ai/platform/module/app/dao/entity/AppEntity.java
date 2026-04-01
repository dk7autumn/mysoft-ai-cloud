package com.mysoft.ai.platform.module.app.dao.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mysoft.platform.query.dao.entity.TenantAuditEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * app实体.
 *
 * @author wgq
 * @since 2026/1/29 10:10
 */
@Getter
@Setter
@TableName("ai_app")
public class AppEntity extends TenantAuditEntity {

    @TableField("name")
    private String name;

    @TableField("code")
    private String code;

    @TableField("sort_key")
    private Integer sortKey;

    @TableField("icon")
    private String icon;

    @TableField("remarks")
    private String remarks;
}