package com.mysoft.ai.platform.module.permission.domain.model;


import com.mysoft.ai.common.domain.model.BaseModel;
import lombok.Getter;
import lombok.Setter;

/**
 * PermissionModel.
 *
 * @author wgq
 * @since 2026/1/28 12:10
 */
@Getter
@Setter
public class PermissionModel extends BaseModel {
    private String appCode;

    private String tableName;

    private String permission;

    private Integer status;

    private String remarks;
}
