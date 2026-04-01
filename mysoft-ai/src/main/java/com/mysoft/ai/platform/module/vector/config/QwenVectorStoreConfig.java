package com.mysoft.ai.platform.module.vector.config;

import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QwenVectorStoreConfig {

    @Bean(name = "embeddingModel")
    public EmbeddingModel qwenEmbeddingModel(@Value("${ai.llm.qwen.base-url}") String baseUrl,
                                             @Value("${ai.llm.qwen.api-key}") String apiKey,
                                             @Value("${ai.llm.qwen.embedding.model-name}") String embeddingModel) {
        OpenAiApi openAiApi = OpenAiApi.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .build();
        return new OpenAiEmbeddingModel(openAiApi, MetadataMode.EMBED,
                OpenAiEmbeddingOptions.builder()
                        .model(embeddingModel)
                        .build());
    }
}
