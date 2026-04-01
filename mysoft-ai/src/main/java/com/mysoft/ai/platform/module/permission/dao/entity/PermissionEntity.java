package com.mysoft.ai.platform.module.permission.dao.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mysoft.platform.query.dao.entity.BaseAuditEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 全职控制实体.
 *
 * @author wgq
 * @since 2026/01/29 10:20:10
 */
@Getter
@Setter
@TableName("ai_permission")
public class PermissionEntity extends BaseAuditEntity {
    @TableField("app_code")
    private String appCode;

    @TableField("table_name")
    private String tableName;

    @TableField("permission")
    private String permission;

    @TableField("status")
    private Integer status;

    @TableField("remarks")
    private String remarks;
}