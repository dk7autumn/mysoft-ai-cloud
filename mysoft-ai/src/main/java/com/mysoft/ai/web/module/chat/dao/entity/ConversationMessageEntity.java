package com.mysoft.ai.web.module.chat.dao.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mysoft.platform.query.dao.entity.BaseAuditEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 会话消息表实体.
 *
 * @author wgq
 */
@Getter
@Setter
@TableName("ai_conversation_message")
public class ConversationMessageEntity extends BaseAuditEntity {
    /**
     * 会话id.
     */
    @TableField("conversation_id")
    private Long conversationId;

    /**
     * 消息id.
     */
    @TableField("message_id")
    private String messageId;

    /**
     * 角色(ai,user)
     */
    @TableField("role")
    private String role;

    /**
     * 消息类型(chart,table,text)
     */
    @TableField("type")
    private String type;

    /**
     * 消息核心(用户问题或者ai的初始消息).
     */
    @TableField("content")
    private String content;

    /**
     * sql内容.
     */
    @TableField("sql_content")
    private String sqlContent;

    @TableField("visual_content")
    private String visualContent;

    @TableField("files")
    private String files;

}
