//package com.mysoft.ai.platform.module.vector.config;
//
//import org.springframework.ai.document.MetadataMode;
//import org.springframework.ai.embedding.EmbeddingModel;
//import org.springframework.ai.openai.OpenAiEmbeddingModel;
//import org.springframework.ai.openai.OpenAiEmbeddingOptions;
//import org.springframework.ai.openai.api.OpenAiApi;
//import org.springframework.ai.vectorstore.redis.RedisVectorStore;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import redis.clients.jedis.JedisPooled;
//
//@Configuration
//public class DeepseekVectorStoreConfig extends VectorStoreConfig {
//
//    @Bean(name = "deepseekEmbeddingModel")
//    public EmbeddingModel deepseekEmbeddingModel(@Value("${ai.llm.deepseek.base-url}") String baseUrl,
//                                                 @Value("${ai.llm.deepseek.api-key}") String apiKey,
//                                                 @Value("${ai.llm.deepseek.embedding.model-name}") String embeddingModel) {
//        OpenAiApi openAiApi = OpenAiApi.builder()
//                .baseUrl(baseUrl)
//                .apiKey(apiKey)
//                .build();
//        return new OpenAiEmbeddingModel(openAiApi, MetadataMode.EMBED,
//                OpenAiEmbeddingOptions.builder()
//                        .model(embeddingModel)
//                        .build());
//    }
//
//    @Bean(name = "deepseekVectorStore")
//    public RedisVectorStore deepseekVectorStore(JedisPooled jedisPooled,
//                                                @Qualifier("deepseekEmbeddingModel") EmbeddingModel deepseekEmbeddingModel) {
//        return RedisVectorStore.builder(jedisPooled, deepseekEmbeddingModel)
//                .indexName(vectorRedisIndex + "deepseek")
//                .prefix(vectorRedisPrefix + "deepseek:")
//                .initializeSchema(true)
//                .build();
//    }
//
//}
