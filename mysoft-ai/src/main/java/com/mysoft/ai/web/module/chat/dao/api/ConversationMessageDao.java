package com.mysoft.ai.web.module.chat.dao.api;

import com.mysoft.ai.web.module.chat.dao.entity.ConversationMessageEntity;
import com.mysoft.platform.query.dao.api.BaseDao;

import java.util.List;

/**
 * 消息dao接口.
 *
 * @author wgq
 */
public interface ConversationMessageDao extends BaseDao<ConversationMessageEntity> {
    
    List<ConversationMessageEntity> selectListByConversationId(Long conversationId);

    List<ConversationMessageEntity> selectListByConversationIds(List<Long> conversationIds);

    Long selectCountByConversationId(Long conversationId);

    ConversationMessageEntity selectByAiMessageId(String messageId);

}
