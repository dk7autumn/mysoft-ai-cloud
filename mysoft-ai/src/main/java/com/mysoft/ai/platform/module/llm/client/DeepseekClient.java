package com.mysoft.ai.platform.module.llm.client;

import com.mysoft.ai.platform.module.llm.client.impl.AbstractLLMClient;
import com.mysoft.ai.platform.module.llm.config.DeepseekConfig;
import com.mysoft.ai.platform.module.llm.config.LLMConfig;
import com.mysoft.ai.platform.module.llm.config.LLMProperties;
import com.mysoft.ai.platform.module.llm.enums.LLMType;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;

/**
 * DeepseekClient
 *
 * @author ququ
 * @since 2026-01-09
 */
@Service
public class DeepseekClient extends AbstractLLMClient {

    public DeepseekClient(LLMProperties llmProperties, ChatMemory chatMemory) {
        super(llmProperties, chatMemory);
    }

    @Override
    public LLMType getLlmType() {
        return LLMType.DEEPSEEK;
    }

    @Override
    protected LLMConfig getLlmConfig() {
        DeepseekConfig config = llmProperties.getDeepseek();
        return config.getLLMConfig();
    }

    @Override
    protected ChatModel createChatModel(String modelName, Double temperature) {
        DeepseekConfig config = llmProperties.getDeepseek();
        if (null == modelName || modelName.isBlank()) {
            modelName = config.getModelName();
        }
        if (null == modelName || modelName.isBlank()) {
            throw new IllegalArgumentException("模型名称为空!");
        }
        if (null == temperature) {
            temperature = config.getTemperature();
        }

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setReadTimeout((int) Duration.ofSeconds(120).toMillis());
        requestFactory.setConnectTimeout((int) Duration.ofSeconds(10).toMillis());

        return OpenAiChatModel.builder()
                .openAiApi(OpenAiApi.builder()
                        .baseUrl(config.getBaseUrl())
                        .apiKey(config.getApiKey())
                        .restClientBuilder(RestClient.builder().requestFactory(requestFactory))
                        .build())
                .defaultOptions(OpenAiChatOptions.builder()
                        .model(modelName)
                        .temperature(temperature)
                        .build())
                .build();
    }

}
