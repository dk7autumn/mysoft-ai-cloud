package com.mysoft.ai.web.module.chat.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mysoft.ai.web.module.chat.dao.api.ConversationMessageDao;
import com.mysoft.ai.web.module.chat.dao.entity.ConversationMessageEntity;
import com.mysoft.ai.web.module.chat.dao.mapper.ConversationMessageMapper;
import com.mysoft.platform.query.dao.impl.BaseDaoImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 消息dao实现类.
 *
 * @author wgq
 */
@Service
public class ConversationMessageDaoImpl extends BaseDaoImpl<ConversationMessageEntity> implements ConversationMessageDao {

    private final ConversationMessageMapper mapper;

    public ConversationMessageDaoImpl(ConversationMessageMapper mapper) {
        super(mapper);
        this.mapper = mapper;
    }

    @Override
    public List<ConversationMessageEntity> selectListByConversationId(Long conversationId) {
        LambdaQueryWrapper<ConversationMessageEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ConversationMessageEntity::getConversationId, conversationId);
        return mapper.selectList(queryWrapper);
    }

    @Override
    public List<ConversationMessageEntity> selectListByConversationIds(List<Long> conversationIds) {
        LambdaQueryWrapper<ConversationMessageEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(ConversationMessageEntity::getConversationId, conversationIds);
        return mapper.selectList(queryWrapper);
    }

    @Override
    public Long selectCountByConversationId(Long conversationId) {
        LambdaQueryWrapper<ConversationMessageEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ConversationMessageEntity::getConversationId, conversationId);
        return mapper.selectCount(queryWrapper);
    }

    @Override
    public ConversationMessageEntity selectByAiMessageId(String messageId) {
        LambdaQueryWrapper<ConversationMessageEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ConversationMessageEntity::getMessageId, messageId);
        queryWrapper.eq(ConversationMessageEntity::getRole, "ai");
        return mapper.selectOne(queryWrapper);
    }

}
