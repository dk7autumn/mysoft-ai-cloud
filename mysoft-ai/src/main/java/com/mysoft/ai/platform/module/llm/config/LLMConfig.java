package com.mysoft.ai.platform.module.llm.config;

import lombok.Getter;
import lombok.Setter;

/**
 * LLMConfig
 *
 * @author ququ
 * @since 2026-01-12
 */
@Getter
@Setter
public class LLMConfig {

    private String baseUrl;
    private String apiKey;
    private String modelName;
    private double temperature = 0.0;
    private boolean enableMemory = true;

}
