package com.mysoft.ai.platform.module.dataset.dao.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mysoft.platform.query.dao.entity.BaseAuditEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName("ai_data_set")
public class DataSetEntity extends BaseAuditEntity {

    /**
     * 数据源id
     */
    @TableField(value = "data_source_id")
    private Long dataSourceId;

    /**
     * 名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 查询sql
     */
    @TableField(value = "query_sql")
    private String querySql;

    /**
     * 备注
     */
    @TableField(value = "remarks")
    private String remarks;


}
