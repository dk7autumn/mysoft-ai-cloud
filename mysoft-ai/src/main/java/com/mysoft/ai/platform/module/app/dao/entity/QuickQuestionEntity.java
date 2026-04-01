package com.mysoft.ai.platform.module.app.dao.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mysoft.platform.query.dao.entity.BaseAuditEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 快捷问题实体类.
 *
 * @author wgq
 * @since 2026/1/29 10:10
 */
@Getter
@Setter
@TableName("ai_quick_question")
public class QuickQuestionEntity extends BaseAuditEntity {

    @TableField("question")
    private String question;

    @TableField("app_code")
    private String appCode;
}