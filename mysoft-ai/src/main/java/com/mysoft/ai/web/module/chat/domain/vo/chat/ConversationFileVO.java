package com.mysoft.ai.web.module.chat.domain.vo.chat;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 会话文件vo.
 *
 * @author wgq
 * @since 2026/1/23 16:29
 */
@Getter
@Setter
public class ConversationFileVO {
    /**
     * 用户id.
     */
    @Schema(title = "用户id")
    private Long userId;

    /**
     * 会话id.
     */
    @Schema(title = "会话id")
    private Long conversationId;

    /**
     * 消息id.
     */
    @Schema(title = "消息id")
    private Long messageId;

    /**
     * 文件id.
     */
    @Schema(title = "文件id")
    private String fileId;

    /**
     * 文件名.
     */
    @Schema(title = "文件名")
    private String fileName;

    /**
     * 目的.
     */
    @Schema(title = "目的")
    private String purpose;
}
