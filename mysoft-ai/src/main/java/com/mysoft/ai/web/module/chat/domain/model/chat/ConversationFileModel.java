package com.mysoft.ai.web.module.chat.domain.model.chat;


import com.mysoft.ai.common.domain.model.BaseModel;
import lombok.Getter;
import lombok.Setter;

/**
 * ConversationFileModel.
 *
 * @author wgq
 * @since 2026/1/23 16:34
 */
@Getter
@Setter
public class ConversationFileModel extends BaseModel {
    /**
     * 用户id.
     */
    private String userId;

    /**
     * 会话id.
     */
    private Long conversationId;

    /**
     * 消息id.
     */
    private Long messageId;

    /**
     * 文件id.
     */
    private String fileId;

    /**
     * 文件名.
     */
    private String fileName;

    /**
     * 目的.
     */
    private String purpose;
}
