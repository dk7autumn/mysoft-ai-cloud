package com.mysoft.ai.web.module.chat.domain.vo.chat;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 会话消息保存vo.
 * @author wgq
 */
@Getter
@Setter
public class ConversationSaveVO {

    @Schema(title = "会话id", required = true)
    private Long conversationId;

    @Schema(title = "消息id", required = true)
    private String messageId;
}
