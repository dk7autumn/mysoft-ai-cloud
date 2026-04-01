package com.mysoft.ai.web.module.chat.domain.model.chat;

import com.mysoft.ai.common.domain.model.BaseModel;
import lombok.Getter;
import lombok.Setter;

/**
 * 返回前端会话实体.
 *
 * @author wgq
 */
@Getter
@Setter
public class ConversationModel extends BaseModel {
    /**
     * 用户id.
     */
    private String userId;

    /**
     * 应用编码.
     */
    private String appCode;

    /**
     * 会话id.
     */
    private String conversationId;

    /**
     * 标题.
     */
    private String title;
}
