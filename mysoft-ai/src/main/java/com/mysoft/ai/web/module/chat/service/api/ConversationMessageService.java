package com.mysoft.ai.web.module.chat.service.api;

import com.mysoft.ai.web.module.chat.domain.model.chat.ConversationMessageModel;
import com.mysoft.ai.web.module.chat.domain.vo.chat.ConversationMessageVO;

import java.util.List;

/**
 * 会话消息service.
 *
 * @author wgq
 */
public interface ConversationMessageService {

    /**
     * 保存消息.
     */
    Long saveMessage(ConversationMessageVO vo);

    /**
     * 删除会话下的所有消息.
     */
    void deleteByConversationId(Long conversationId);

    /**
     * 批量删除会话消息.
     */
    void deleteByConversationIds(List<Long> conversationIds);

    /*
     * 统计会话下的消息数量.
     */
    Long countByConversationId(Long conversationId);

    /**
     * 通过messageId查询ai消息.
     */
    ConversationMessageModel selectByAiMessageId(String messageId);

}
