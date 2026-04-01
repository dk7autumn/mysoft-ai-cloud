package com.mysoft.ai.platform.module.datasource.domain.model;

import com.mysoft.ai.common.domain.model.BaseModel;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DataSourceModel extends BaseModel {

    /**
     * 名称
     */
    private String name;

    /**
     * 类型
     */
    private String type;

    /**
     * 驱动类
     */
    private String driverClass;

    /**
     * 连接地址
     */
    private String url;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 备注
     */
    private String remarks;

}
