package com.mysoft.ai.platform.module.llm.service;

import com.mysoft.ai.platform.module.llm.client.api.LLMClient;
import com.mysoft.ai.platform.module.llm.enums.LLMType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 大模型客户端工厂类，用于创建不同的模型客户端实例。
 *
 * @author ququ
 * @since 2026-01-09
 */
@Component
public class LLMClientService {

    private final Map<LLMType, LLMClient> llmClientMap;

    @Autowired
    public LLMClientService(List<LLMClient> clients) {
        this.llmClientMap = clients.stream()
                .collect(Collectors.toMap(LLMClient::getLlmType, Function.identity()));
    }

//    public LLMClient getClient(LLMType llmType) {
//        return llmClientMap.get(llmType);
//    }
//
//    public LLMClient getDefaultClient() {
//        return llmClientMap.get(LLMType.DEEPSEEK);
//    }

    // 独立提供返回不同客户端的方法，避免暴露LLMType

    public LLMClient deepseek() {
        return llmClientMap.get(LLMType.DEEPSEEK);
    }

    public LLMClient qwen() {
        return llmClientMap.get(LLMType.QWEN);
    }

    public LLMClient qwenTurbo() {
        return llmClientMap.get(LLMType.QWEN_TURBO);
    }

}
