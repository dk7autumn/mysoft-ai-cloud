package com.mysoft.ai.platform.module.llm.client.api;

import com.mysoft.ai.common.domain.LLMClientRequest;
import com.mysoft.ai.platform.module.llm.enums.LLMType;
import reactor.core.publisher.Flux;

import java.util.function.Consumer;

/**
 * 大模型接口调用统一实现
 *
 * @author ququ
 * @since 2026-01-09
 */
public interface LLMClient {

    /**
     * 获取模型类型
     */
    LLMType getLlmType();

    /**
     * 单次对话（默认使用记忆）
     */
    String chat(LLMClientRequest request);

    /**
     * 流式对话（默认使用记忆）
     */
    Flux<String> chatStream(LLMClientRequest request);


    Flux<String> chatStream(LLMClientRequest request, Consumer<String> consumer);

}
