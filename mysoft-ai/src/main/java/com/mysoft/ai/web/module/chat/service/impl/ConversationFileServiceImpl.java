package com.mysoft.ai.web.module.chat.service.impl;


import com.mysoft.ai.web.module.chat.dao.api.ConversationFileDao;
import com.mysoft.ai.web.module.chat.dao.entity.ConversationFileEntity;
import com.mysoft.ai.web.module.chat.domain.vo.chat.ConversationFileVO;
import com.mysoft.ai.web.module.chat.service.api.ConversationFileService;
import com.mysoft.common.core.assist.Assert;
import com.mysoft.common.core.util.ObjectUtils;
import com.mysoft.platform.exception.WebApiException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * ConversationFileServiceImpl.
 *
 * @author wgq
 * @since 2026/1/23 16:37
 */
@Service
@Slf4j
@AllArgsConstructor
public class ConversationFileServiceImpl implements ConversationFileService {

    private final ConversationFileDao conversationFileDao;

    @Override
    public void saveFile(ConversationFileVO vo) {
        try {
            Long conversationId = vo.getConversationId();
            Long messageId = vo.getMessageId();
            String fileId = vo.getFileId();
            String fileName = vo.getFileName();
            String purpose = vo.getPurpose();
            Assert.notNull(conversationId, "conversationId 不能为空!");
            Assert.notNull(messageId, "messageId 不能为空!");
            Assert.notBlank(fileId, "fileId 不能为空!");
            Assert.notBlank(fileName, "fileName 不能为空!");

            ConversationFileEntity conversationFile = new ConversationFileEntity();
            conversationFile.setUserId(vo.getUserId());
            conversationFile.setConversationId(conversationId);
            conversationFile.setMessageId(messageId);
            conversationFile.setFileId(fileId);
            conversationFile.setFileName(fileName);
            conversationFile.setPurpose(ObjectUtils.isBlank(purpose) ? "file-extract" : vo.getPurpose());

            conversationFileDao.save(conversationFile);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new WebApiException("保存会话文件失败");
        }
    }
}
