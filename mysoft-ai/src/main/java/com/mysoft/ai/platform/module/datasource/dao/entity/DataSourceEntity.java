package com.mysoft.ai.platform.module.datasource.dao.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mysoft.platform.query.dao.entity.BaseAuditEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName("ai_data_source")
public class DataSourceEntity extends BaseAuditEntity {

    /**
     * 名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 类型
     */
    @TableField(value = "type")
    private String type;

    /**
     * 驱动类
     */
    @TableField(value = "driver_class")
    private String driverClass;

    /**
     * 连接地址
     */
    @TableField(value = "url")
    private String url;

    /**
     * 用户名
     */
    @TableField(value = "username")
    private String username;

    /**
     * 密码
     */
    @TableField(value = "password")
    private String password;

    /**
     * 备注
     */
    @TableField(value = "remarks")
    private String remarks;


}
