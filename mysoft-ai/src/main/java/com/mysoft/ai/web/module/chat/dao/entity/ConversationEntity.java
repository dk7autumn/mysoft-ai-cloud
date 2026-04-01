package com.mysoft.ai.web.module.chat.dao.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mysoft.platform.query.dao.entity.TenantAuditEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 会话表实体类.
 *
 * @author wgq
 */
@Getter
@Setter
@TableName("ai_conversation")
public class ConversationEntity extends TenantAuditEntity {

    /**
     * 用户id.
     */
    @TableField("user_id")
    private String userId;

    @TableField("app_code")
    private String appCode;

    /**
     * 标题.
     */
    @TableField("title")
    private String title;

}
