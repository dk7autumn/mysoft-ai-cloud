package com.mysoft.ai.web.module.chat.service;


import com.mysoft.ai.common.domain.LLMClientRequest;
import com.mysoft.ai.common.domain.QwenFileInfo;
import com.mysoft.ai.web.base.WebBaseService;
import com.mysoft.ai.web.module.chat.constant.ChatConstants;
import com.mysoft.ai.web.module.chat.domain.vo.chat.ConversationMessageVO;
import com.mysoft.ai.web.module.chat.service.api.ConversationMessageService;
import com.mysoft.common.core.util.ObjectUtils;
import com.mysoft.common.token.UserContext;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.function.Consumer;

/**
 * @author wgq
 * @since 2026/3/24 11:35
 */
@Service
@AllArgsConstructor
public class GeneralChatService extends WebBaseService {

    private final ConversationMessageService conversationMessageService;

    public Flux<String> think(List<QwenFileInfo> files, String question, String messageId, Long conversationId) {
        Flux<String> result = Flux.just();
        String currentUserId = UserContext.getUserId();
        //保存问题
        Consumer<String> saveConsumer = data -> {
            UserContext.setUserId(currentUserId);
            ConversationMessageVO vo = new ConversationMessageVO();
            vo.setConversationId(conversationId);
            vo.setMessageId(messageId);
            vo.setContent(data);
            vo.setRole("ai");
            vo.setType(ChatConstants.TEXT_TYPE);
            conversationMessageService.saveMessage(vo);
        };

        if (!ObjectUtils.isEmpty(files)) {
            //分析
            LLMClientRequest llmClientRequest = LLMClientRequest.builder().stream(true)
                    .enableMemory(false).conversationId(conversationId.toString())
                    .systemMessage(ChatConstants.DEFAULT_PROMPT).userMessage(question).filePaths(files)
                    .build();
            result = this.getPlatformServiceFacade().getCustomizeLLMService()
                    .generalChatStream(llmClientRequest, saveConsumer);
        } else {
            LLMClientRequest llmClientRequest = LLMClientRequest.builder().stream(true)
                    .enableMemory(false).conversationId(conversationId.toString())
                    .systemMessage(ChatConstants.DEFAULT_PROMPT).userMessage(question)
                    .build();
            result = this.getPlatformServiceFacade().getCustomizeLLMService()
                    .generalChatStream(llmClientRequest, saveConsumer);
        }
        return result;
    }

    public Flux<String> openChat(String question) {
        LLMClientRequest llmClientRequest = LLMClientRequest.builder().stream(true)
                .enableMemory(false).systemMessage(ChatConstants.DEFAULT_PROMPT)
                .userMessage(question).conversationId("000")
                .build();
        return this.getPlatformServiceFacade().getCustomizeLLMService().generalChatStream(llmClientRequest);
    }
}
