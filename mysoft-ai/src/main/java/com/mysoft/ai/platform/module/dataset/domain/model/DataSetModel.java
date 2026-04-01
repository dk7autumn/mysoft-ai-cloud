package com.mysoft.ai.platform.module.dataset.domain.model;

import com.mysoft.ai.common.domain.model.BaseModel;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DataSetModel extends BaseModel {

    /**
     * 数据源id
     */
    private Long dataSourceId;

    /**
     * 名称
     */
    private String name;

    /**
     * 查询sql
     */
    private String querySql;

    /**
     * 备注
     */
    private String remarks;

}
