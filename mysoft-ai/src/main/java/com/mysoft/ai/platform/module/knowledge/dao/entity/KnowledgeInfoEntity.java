package com.mysoft.ai.platform.module.knowledge.dao.entity;


import com.baomidou.mybatisplus.annotation.TableName;
import com.mysoft.platform.query.dao.entity.BaseAuditEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * KnowledgeInfoEntity.
 *
 * @author wgq
 * @since 2026/3/18 15:50
 */
@Getter
@Setter
@TableName("ai_knowledge_info")
public class KnowledgeInfoEntity extends BaseAuditEntity {

    /**
     * 对应向量库中集合名称.
     */
    private Long knowledgeId;
    /**
     * 文件id(对应向量库元数据中 的source_id).
     */
    private String fileId;

    private String fileName;

    private Integer chunkCount;

    /**
     * 状态(0:关闭;1:开启)
     */
    private Integer status;
}
