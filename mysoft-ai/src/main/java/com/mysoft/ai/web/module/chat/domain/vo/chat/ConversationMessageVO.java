package com.mysoft.ai.web.module.chat.domain.vo.chat;

import com.mysoft.platform.web.PageVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 会话消息参数.
 *
 * @author wgq
 */
@Getter
@Setter
public class ConversationMessageVO extends PageVO {
    private Long id;

    /**
     * 会话id.
     */
    @Schema(title = "会话id", required = true)
    private Long conversationId;

    /**
     * 消息id.
     */
    @Schema(title = "消息id", required = true)
    private String messageId;

    /**
     * 角色(ai,user)
     */
    @Schema(title = "角色(ai,user)", required = true)
    private String role;

    @Schema(title = "消息类型(text,bar,line,pie,table)", required = true)
    private String type;

    @Schema(title = "消息内容", required = true)
    private String content;

    @Schema(title = "sql语句")
    private String sqlContent;

    @Schema(title = "可视化内容")
    private String visualContent;

    @Schema(title = "文件")
    private String files;
}
