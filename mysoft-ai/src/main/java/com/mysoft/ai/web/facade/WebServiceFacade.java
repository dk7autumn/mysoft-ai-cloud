package com.mysoft.ai.web.facade;

import com.mysoft.ai.web.module.chat.service.api.ChatService;
import com.mysoft.ai.web.module.chat.service.api.ConversationFileService;
import com.mysoft.ai.web.module.chat.service.api.ConversationMessageService;
import com.mysoft.ai.web.module.chat.service.api.ConversationService;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Getter
public class WebServiceFacade {

    @Autowired
    private ConversationService conversationService;

    @Autowired
    private ConversationMessageService conversationMessageService;

    @Autowired
    private ChatService chatService;

    @Autowired
    private ConversationFileService conversationFileService;
}
