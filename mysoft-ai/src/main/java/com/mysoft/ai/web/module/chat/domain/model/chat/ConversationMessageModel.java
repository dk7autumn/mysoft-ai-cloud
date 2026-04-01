package com.mysoft.ai.web.module.chat.domain.model.chat;

import com.mysoft.ai.common.domain.model.BaseModel;
import lombok.Getter;
import lombok.Setter;

/**
 * 返回前端的会话消息.
 *
 * @author wgq
 */
@Getter
@Setter
public class ConversationMessageModel extends BaseModel {
    /**
     * 会话id.
     */
    private String conversationId;

    /**
     * 消息id.
     */
    private String messageId;

    /**
     * 角色(ai,user)
     */
    private String role;

    /**
     * 消息类型（table，chart，text）.
     */
    private String type;

    /**
     * 消息核心(用户问题或者ai的初始消息).
     */
    private String content;

    /**
     * sql.
     */
    private String sqlContent;

    /**
     * 可视化内容.
     */
    private String visualContent;

    /**
     * 文件.
     */
    private String files;

}
