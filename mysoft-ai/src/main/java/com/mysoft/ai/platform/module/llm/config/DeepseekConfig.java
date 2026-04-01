package com.mysoft.ai.platform.module.llm.config;

import lombok.Getter;
import lombok.Setter;

/**
 * DeepSeekConfig
 *
 * @author ququ
 * @since 2026-01-12
 */
@Setter
@Getter
public class DeepseekConfig extends LLMConfig {

    // 如果存在非标字段在此处添加

    public LLMConfig getLLMConfig() {
        LLMConfig config = new LLMConfig();
        config.setBaseUrl(this.getBaseUrl());
        config.setApiKey(this.getApiKey());
        config.setModelName(this.getModelName());
        config.setTemperature(this.getTemperature());
        config.setEnableMemory(this.isEnableMemory());
        return config;
    }

}
