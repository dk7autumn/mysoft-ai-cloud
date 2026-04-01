package com.mysoft.ai.web.module.chat.domain.vo.chat;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 会话详情参数.
 * @author wgq
 */
@Getter
@Setter
public class ConversationDetailVO {

    /**
     * 会话id.
     */
    @Schema(title = "会话id", required = true)
    private Long id;
}
