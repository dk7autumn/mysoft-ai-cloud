package com.mysoft.ai.web.module.chat.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mysoft.ai.web.module.chat.dao.api.ConversationDao;
import com.mysoft.ai.web.module.chat.dao.entity.ConversationEntity;
import com.mysoft.ai.web.module.chat.dao.mapper.ConversationMapper;
import com.mysoft.platform.query.dao.impl.BaseDaoImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 会话dao实现.
 *
 * @author wgq
 */
@Service
public class ConversationDaoImpl extends BaseDaoImpl<ConversationEntity> implements ConversationDao {
    private final ConversationMapper mapper;

    public ConversationDaoImpl(ConversationMapper mapper) {
        super(mapper);
        this.mapper = mapper;
    }

    @Override
    public List<ConversationEntity> getConversationByUserId(String userId) {
        LambdaQueryWrapper<ConversationEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ConversationEntity::getUserId, userId);
        queryWrapper.orderByDesc(ConversationEntity::getCreateDate);
        return mapper.selectList(queryWrapper);
    }

}
