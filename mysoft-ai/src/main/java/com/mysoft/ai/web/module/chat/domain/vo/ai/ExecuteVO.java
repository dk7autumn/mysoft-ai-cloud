package com.mysoft.ai.web.module.chat.domain.vo.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 第二步执行,请求参数.
 *
 * @author wgq
 */
@Getter
@Setter
public class ExecuteVO {

    @Schema(title = "用户问题", required = true)
    private String question;

    @Schema(title = "会话id", required = true)
    private Long conversationId;

    @Schema(title = "消息id", required = true)
    private String messageId;

    @Schema(title = "意图推理")
    private String inference;

    @Schema(title = "appCode")
    private String appCode = "default";
}
