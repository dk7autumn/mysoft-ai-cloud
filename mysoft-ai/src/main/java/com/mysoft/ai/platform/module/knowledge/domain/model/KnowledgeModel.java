package com.mysoft.ai.platform.module.knowledge.domain.model;

import com.mysoft.ai.common.domain.model.BaseModel;
import lombok.Getter;
import lombok.Setter;

/**
 * KnowledgeModel.
 *
 * @author wgq
 * @since 2026/3/18 9:45
 */
@Getter
@Setter
public class KnowledgeModel extends BaseModel {

    /**
     * 名称
     */
    private String name;

    /**
     * 用户id.
     */
    private String userId;

    /**
     * 类型
     */
    private Integer type;

    /**
     * 描述
     */
    private String description;

}
