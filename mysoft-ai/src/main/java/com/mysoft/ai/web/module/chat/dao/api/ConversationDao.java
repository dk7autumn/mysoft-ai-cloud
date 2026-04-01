package com.mysoft.ai.web.module.chat.dao.api;

import com.mysoft.ai.web.module.chat.dao.entity.ConversationEntity;
import com.mysoft.platform.query.dao.api.BaseDao;

import java.util.List;

/**
 * 会话Dao.
 *
 * @author wgq
 */
public interface ConversationDao extends BaseDao<ConversationEntity> {
    /**
     * 通过用户id去获取.
     */
    List<ConversationEntity> getConversationByUserId(String userId);
}
