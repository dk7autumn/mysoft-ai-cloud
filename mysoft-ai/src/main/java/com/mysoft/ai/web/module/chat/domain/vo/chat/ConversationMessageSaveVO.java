package com.mysoft.ai.web.module.chat.domain.vo.chat;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 会话消息保存vo.
 *
 * @author wgq
 */
@Getter
@Setter
public class ConversationMessageSaveVO {

    @Schema(title = "会话id", required = true)
    private Long conversationId;

    @Schema(title = "消息id", required = true)
    private String messageId;

    @Schema(title = "角色(ai,user)", required = true)
    private String role;

    @Schema(title = "消息类型(text,bar,line,pie,table)", required = true)
    private String type;

    @Schema(hidden = true)
    private String sql;

    @Schema(title = "消息内容", required = true)
    private String content;

    @Schema(title = "文件")
    private String files;

}
