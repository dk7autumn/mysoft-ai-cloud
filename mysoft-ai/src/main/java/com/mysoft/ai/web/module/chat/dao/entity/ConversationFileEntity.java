package com.mysoft.ai.web.module.chat.dao.entity;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mysoft.platform.query.dao.entity.BaseAuditEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 会话用户上传实体.
 *
 * @author wgq
 * @since 2026/1/23 16:13
 */
@Getter
@Setter
@TableName("ai_conversation_file")
public class ConversationFileEntity extends BaseAuditEntity {

    /**
     * 用户id.
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 会话id.
     */
    @TableField("conversation_id")
    private Long conversationId;

    /**
     * 消息id.
     */
    @TableField("message_id")
    private Long messageId;

    /**
     * 文件id.
     */
    @TableField("file_id")
    private String fileId;

    /**
     * 文件名.
     */
    @TableField("file_name")
    private String fileName;

    /**
     * 目的.
     */
    @TableField("purpose")
    private String purpose;

}
