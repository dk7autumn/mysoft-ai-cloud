package com.mysoft.ai.platform.module.feedback.dao.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mysoft.platform.query.dao.entity.TenantAuditEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 反馈实体.
 *
 * @author wgq
 * @since 2026/01/29 10:20:10
 */
@Getter
@Setter
@TableName("ai_feedback")
public class FeedBackEntity extends TenantAuditEntity {
    @TableField("question")
    private String question;

    @TableField("generated_sql")
    private String generatedSql;

    @TableField("prompt")
    private String prompt;

    @TableField("request_id")
    private String requestId;

    /**
     * 0:未反馈  1:已反馈
     */
    @TableField("status")
    private Integer status;

    /**
     * 反馈类型，只能是 like 或 dislike
     */
    @TableField("feedback_type")
    private Integer feedbackType;

    @TableField("rating")
    private Integer rating;

    @TableField("context_count")
    private Integer contextCount;

    @TableField("correct_sql")
    private String correctSql;

    @TableField("vanna_tenant_id")
    private String vannaTenantId;
}