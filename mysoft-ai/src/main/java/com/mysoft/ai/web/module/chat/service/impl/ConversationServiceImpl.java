package com.mysoft.ai.web.module.chat.service.impl;

import com.mysoft.ai.web.module.chat.constant.ChatConstants;
import com.mysoft.ai.web.module.chat.dao.api.ConversationDao;
import com.mysoft.ai.web.module.chat.dao.api.ConversationMessageDao;
import com.mysoft.ai.web.module.chat.dao.entity.ConversationEntity;
import com.mysoft.ai.web.module.chat.dao.entity.ConversationMessageEntity;
import com.mysoft.ai.web.module.chat.domain.convert.ConversationConvert;
import com.mysoft.ai.web.module.chat.domain.convert.ConversationMessageConvert;
import com.mysoft.ai.web.module.chat.domain.model.chat.ConversationDetailModel;
import com.mysoft.ai.web.module.chat.domain.model.chat.ConversationMessageModel;
import com.mysoft.ai.web.module.chat.domain.model.chat.ConversationModel;
import com.mysoft.ai.web.module.chat.domain.vo.chat.ConversationCreateVO;
import com.mysoft.ai.web.module.chat.domain.vo.chat.ConversationUpdateVO;
import com.mysoft.ai.web.module.chat.service.api.ConversationMessageService;
import com.mysoft.ai.web.module.chat.service.api.ConversationService;
import com.mysoft.common.core.assist.Assert;
import com.mysoft.common.core.util.ObjectUtils;
import com.mysoft.common.token.UserContext;
import com.mysoft.platform.exception.WebApiException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * 会话服务实现.
 *
 * @author wgq
 */
@Service
@Slf4j
@AllArgsConstructor
public class ConversationServiceImpl implements ConversationService {

    private final ConversationDao conversationDao;

    private final ConversationMessageDao conversationMessageDao;

    private final ConversationMessageService conversationMessageService;

    @Override
    public ConversationModel create(ConversationCreateVO chatVo) {
        try {
            String appCode = chatVo.getAppCode();
            Assert.notBlank(appCode, "appCode 不能为空!");

            ConversationEntity conversationEntity = ConversationConvert.INSTANCE.toEntity(chatVo);
            if (ObjectUtils.isBlank(chatVo.getTitle())) {
                conversationEntity.setTitle(ChatConstants.NEW_CONVERSATION_TITLE);
            }
            conversationEntity.setUserId(UserContext.getUserId());
            conversationDao.save(conversationEntity);
            return ConversationConvert.INSTANCE.toModel(conversationEntity);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new WebApiException("创建会话失败");
        }
    }

    @Override
    public List<ConversationModel> getList() {
        try {
            List<ConversationEntity> entityList = conversationDao.getConversationByUserId(UserContext.getUserId());
            return entityList.stream()
                    .map(ConversationConvert.INSTANCE::toModel)
                    .toList();
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new WebApiException("获取列表失败");
        }
    }

    @Override
    public ConversationDetailModel getInfo(Long id) {
        try {
            Assert.notNull(id, "id不能为空!");

            ConversationEntity entity = conversationDao.selectById(id);
            if (Objects.isNull(entity)) {
                throw new WebApiException("会话不存在!");
            }

            Long conversationId = entity.getId();
            ConversationDetailModel conversationDetailModel = new ConversationDetailModel();
            conversationDetailModel.setId(conversationId);
            conversationDetailModel.setUserId(UserContext.getUserId());
            conversationDetailModel.setCreateDate(entity.getCreateDate());
            conversationDetailModel.setModifyDate(entity.getModifyDate());
            conversationDetailModel.setTitle(entity.getTitle());

            List<ConversationMessageEntity> messages = conversationMessageDao.selectListByConversationId(conversationId);
            if (!ObjectUtils.isEmpty(messages)) {
                List<ConversationMessageModel> collect = messages.stream()
                        .map(ConversationMessageConvert.INSTANCE::toModel)
                        .toList();
                conversationDetailModel.setMessages(collect);
            }
            return conversationDetailModel;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new WebApiException("查询详情失败");
        }
    }

    @Transactional
    @Override
    public void delete(List<Long> ids) {
        try {
            Assert.notEmpty(ids, "会话id不能为空!");
            // 删主表
            conversationDao.deleteByIds(ids);
            // 删从表
            conversationMessageService.deleteByConversationIds(ids);
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new WebApiException("删除会话异常!");
        }
    }

    @Override
    public void updateTitle(ConversationUpdateVO vo) {
        try {
            Long conversationId = vo.getId();
            String title = vo.getTitle();

            Assert.notNull(conversationId, "conversationId不能为空!");
            Assert.notBlank(title, "标题 不能为空!");

            ConversationEntity entity = conversationDao.selectById(conversationId);
            if (ObjectUtils.isEmpty(entity)) {
                throw new WebApiException("会话不存在!");
            }

            entity.setTitle(title);
            conversationDao.save(entity);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new WebApiException("更新会话失败");
        }
    }

    @Override
    public void firstChat(Long conversationId, String question) {
        try {
            ConversationEntity conversation = conversationDao.selectById(conversationId);
            if (!ObjectUtils.isEmpty(conversation)) {
                Long l = conversationMessageDao.selectCountByConversationId(conversationId);
                if (l == 0) {
                    //初次对话,后端自动修改标题
                    String trim = question.trim();
                    String title = trim.length() > 50 ? trim.substring(0, 50) : trim;
                    conversation.setTitle(title);
                    conversationDao.save(conversation);
                }
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new WebApiException("更新会话标题失败");
        }
    }
}
