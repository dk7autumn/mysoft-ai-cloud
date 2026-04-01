package com.mysoft.ai.platform.module.app.domain.model;


import com.mysoft.ai.common.domain.model.BaseModel;
import lombok.Getter;
import lombok.Setter;

/**
 * AppModel.
 *
 * @author wgq
 * @since 2026/1/28 12:10
 */
@Getter
@Setter
public class AppModel extends BaseModel {
    private String name;

    private String code;

    private Integer sortKey;

    private String icon;

    private String remarks;
}
