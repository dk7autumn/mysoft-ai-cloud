package com.mysoft.ai.platform.module.llm.client.impl;

import com.mysoft.ai.common.domain.LLMClientRequest;
import com.mysoft.ai.platform.module.llm.client.api.LLMClient;
import com.mysoft.ai.platform.module.llm.config.LLMConfig;
import com.mysoft.ai.platform.module.llm.config.LLMProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.ChatOptions;
import reactor.core.publisher.Flux;

import java.util.function.Consumer;

/**
 * AbstractLLMClient
 *
 * @author ququ
 * @since 2026-01-12
 */
@Slf4j
public abstract class AbstractLLMClient implements LLMClient {

    protected final ChatMemory chatMemory;

    protected LLMProperties llmProperties;
    protected ChatClient chatClient;

    protected AbstractLLMClient(LLMProperties llmProperties, ChatMemory chatMemory) {
        this.llmProperties = llmProperties;
        this.chatMemory = chatMemory;
    }

    protected abstract LLMConfig getLlmConfig();

    /**
     * 创建ChatModel（由子类实现）
     */
    protected abstract ChatModel createChatModel(String modelName, Double temperature);

    private void createChatClient(ChatModel chatModel, Boolean enableMemory) {
        if (null != chatClient) {
            return;
        }
        LLMConfig config = getLlmConfig();
        ChatClient.Builder builder = ChatClient.builder(chatModel)
                .defaultOptions(ChatOptions.builder()
                        .model(config.getModelName())
                        .temperature(config.getTemperature())
                        .build()
                );
        if (Boolean.TRUE.equals(enableMemory)) {
            builder.defaultAdvisors(new MessageChatMemoryAdvisor(chatMemory));
        }
        chatClient = builder.build();
    }

    @Override
    public String chat(LLMClientRequest request) {
        String systemMessage = request.getSystemMessage();
        String userMessage = request.getUserMessage();
        String conversationId = request.getConversationId();
        Boolean enableMemory = request.getEnableMemory();
        String modelName = request.getModelName();
        Double temperature = request.getTemperature();

        if (null == conversationId || conversationId.isBlank()) {
            throw new IllegalArgumentException("会话id为空!");
        }

        ChatModel chatModel = createChatModel(modelName, temperature);
        this.createChatClient(chatModel, enableMemory);

        if (Boolean.TRUE.equals(enableMemory)) {
            return chatClient.prompt()
                    .system(systemMessage)
                    .user(userMessage)
                    .advisors(advisorSpec -> advisorSpec.param(MessageChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY, conversationId))
                    .call()
                    .content();
        }
        return chatClient.prompt()
                .system(systemMessage)
                .user(userMessage)
                .call()
                .content();
    }

    @Override
    public Flux<String> chatStream(LLMClientRequest request) {
        String systemMessage = request.getSystemMessage();
        String userMessage = request.getUserMessage();
        String conversationId = request.getConversationId();
        Boolean enableMemory = request.getEnableMemory();
        String modelName = request.getModelName();
        Double temperature = request.getTemperature();

        if (null == conversationId || conversationId.isBlank()) {
            throw new IllegalArgumentException("会话id为空!");
        }

        ChatModel chatModel = createChatModel(modelName, temperature);
        this.createChatClient(chatModel, enableMemory);

        if (Boolean.TRUE.equals(enableMemory)) {
            return chatClient.prompt()
                    .system(systemMessage)
                    .user(userMessage)
                    .advisors(advisorSpec -> advisorSpec.param(MessageChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY, conversationId))
                    .stream()
                    .content();
        }
        return chatClient.prompt()
                .system(systemMessage)
                .user(userMessage)
                .stream()
                .content();
    }

    @Override
    public Flux<String> chatStream(LLMClientRequest request, Consumer<String> consumer) {
        Flux<String> stream = chatStream(request);
        StringBuilder streamData = new StringBuilder();
        return stream
                .doOnNext(streamData::append)
                .doFinally(signalType -> {
                    String allData = streamData.toString();
                    if (!allData.isBlank()) {
                        consumer.accept(allData);
                    }
                    log.debug("流式对话结束：signalType={}", signalType);
                });
    }

}