package com.mysoft.ai.web.module.chat.domain.vo.chat;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 会话创建参数.
 *
 * @author wgq
 */
@Getter
@Setter
public class ConversationCreateVO {

    /**
     * 标题.
     */
    @Schema(title = "标题")
    private String title;

    @Schema(title = "应用编码")
    private String appCode;

}
