package com.mysoft.ai.web.module.chat.domain.vo.chat;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 会话参数.
 *
 * @author wgq
 */
@Getter
@Setter
public class ConversationVO {

    /**
     * 用户id.
     */
    @Schema(title = "会话id", required = true)
    private Long userId;

    /**
     * 标题.
     */
    @Schema(title = "标题")
    private String title;
}
