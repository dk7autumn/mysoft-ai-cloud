package com.mysoft.ai.platform.module.llm.config;


import lombok.Getter;
import lombok.Setter;

/**
 * DoubaoConfig.
 *
 * @author wgq
 * @since 2026/1/22 11:03
 */
@Getter
@Setter
public class DoubaoConfig extends LLMConfig {

    private String modelWithVision = "doubao-seed-1-8-251228";
    private int fileProcessingTimeout = 60;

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
