package com.mysoft.ai.platform.module.knowledge.dao.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mysoft.platform.query.dao.entity.BaseAuditEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * KnowledgeEntity.
 *
 * @author wgq
 * @since 2026/3/18 9:45
 */
@Getter
@Setter
@TableName("ai_knowledge")
public class KnowledgeEntity extends BaseAuditEntity {

    @TableField(value = "name")
    private String name;

    @TableField(value = "user_id")
    private String userId;

    @TableField(value = "type")
    private Integer type;

    @TableField(value = "description")
    private String description;

}
