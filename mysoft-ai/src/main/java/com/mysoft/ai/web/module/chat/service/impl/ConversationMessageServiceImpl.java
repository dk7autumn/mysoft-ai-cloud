package com.mysoft.ai.web.module.chat.service.impl;

import com.mysoft.ai.web.module.chat.dao.api.ConversationMessageDao;
import com.mysoft.ai.web.module.chat.dao.entity.ConversationMessageEntity;
import com.mysoft.ai.web.module.chat.domain.convert.ConversationMessageConvert;
import com.mysoft.ai.web.module.chat.domain.model.chat.ConversationMessageModel;
import com.mysoft.ai.web.module.chat.domain.vo.chat.ConversationMessageVO;
import com.mysoft.ai.web.module.chat.service.api.ConversationMessageService;
import com.mysoft.common.core.assist.Assert;
import com.mysoft.common.core.util.ObjectUtils;
import com.mysoft.platform.exception.WebApiException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 会话消息service实现.
 *
 * @author wgq
 */
@Service
@Slf4j
@AllArgsConstructor
public class ConversationMessageServiceImpl implements ConversationMessageService {

    private final ConversationMessageDao conversationMessageDao;

    @Override
    public Long saveMessage(ConversationMessageVO vo) {
        try {
            Assert.notNull(vo.getConversationId(), "conversationId 不能为空!");
            Assert.notBlank(vo.getMessageId(), "messageId 不能为空!");
            Assert.notBlank(vo.getRole(), "role 不能为空!");
            Assert.notNull(vo.getType(), "type 不能为空!");

            ConversationMessageEntity assistantMessage = new ConversationMessageEntity();
            assistantMessage.setConversationId(vo.getConversationId());
            assistantMessage.setMessageId(vo.getMessageId());
            assistantMessage.setRole(vo.getRole());
            assistantMessage.setType(vo.getType());
            assistantMessage.setContent(vo.getContent());

            if (!ObjectUtils.isBlank(vo.getSqlContent())) {
                assistantMessage.setSqlContent(vo.getSqlContent());
            }

            if (!ObjectUtils.isBlank(vo.getFiles())) {
                assistantMessage.setFiles(vo.getFiles());
            }

            if (!ObjectUtils.isEmpty(vo.getId())){
                assistantMessage.setId(vo.getId());
            }
            if (!ObjectUtils.isBlank(vo.getVisualContent())){
                assistantMessage.setVisualContent(vo.getVisualContent());
            }
            ConversationMessageEntity entity = conversationMessageDao.save(assistantMessage);
            return entity.getId();
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new WebApiException("保存消息失败");
        }
    }



    @Override
    public void deleteByConversationId(Long conversationId) {
        try {
            Assert.notNull(conversationId, "conversationId不能为空!");

            List<ConversationMessageEntity> list = conversationMessageDao.selectListByConversationId(conversationId);
            if (!ObjectUtils.isEmpty(list)) {
                conversationMessageDao.deleteByIds(list.stream().map(ConversationMessageEntity::getId).collect(Collectors.toList()));
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new WebApiException("删除会话失败");
        }
    }

    @Override
    public void deleteByConversationIds(List<Long> conversationIds) {
        try {
            Assert.notEmpty(conversationIds, "conversationIds不能为空!");
            List<ConversationMessageEntity> messages = conversationMessageDao.selectListByConversationIds(conversationIds);
            if (!ObjectUtils.isEmpty(messages)) {
                List<Long> ids = messages.stream().map(ConversationMessageEntity::getId).collect(Collectors.toList());
                conversationMessageDao.deleteByIds(ids);
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new WebApiException("删除会话失败");
        }
    }

    @Override
    public Long countByConversationId(Long conversationId) {
        return conversationMessageDao.selectCountByConversationId(conversationId);
    }

    @Override
    public ConversationMessageModel selectByAiMessageId(String messageId) {
        ConversationMessageEntity entity = conversationMessageDao.selectByAiMessageId(messageId);
        return ConversationMessageConvert.INSTANCE.toModel(entity);
    }
}
