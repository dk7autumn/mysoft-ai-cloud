package com.mysoft.ai.web.module.chat.dao.impl;


import com.mysoft.ai.web.module.chat.dao.api.ConversationFileDao;
import com.mysoft.ai.web.module.chat.dao.entity.ConversationFileEntity;
import com.mysoft.ai.web.module.chat.dao.mapper.ConversationFileMapper;
import com.mysoft.platform.query.dao.impl.BaseDaoImpl;
import org.springframework.stereotype.Service;

/**
 * ConversationFileDaoImpl.
 *
 * @author wgq
 * @since 2026/1/23 16:19
 */
@Service
public class ConversationFileDaoImpl extends BaseDaoImpl<ConversationFileEntity> implements ConversationFileDao {
    private final ConversationFileMapper mapper;

    public ConversationFileDaoImpl(ConversationFileMapper mapper) {
        super(mapper);
        this.mapper = mapper;
    }
}
