package com.mysoft.ai.platform.module.llm.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;
import org.springframework.stereotype.Component;

/**
 * 大模型接口配置
 *
 * @author ququ
 * @since 2026-01-12
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "ai.llm")
public class LLMProperties {

    @NestedConfigurationProperty
    private DeepseekConfig deepseek;

    @NestedConfigurationProperty
    private QianwenConfig qwen;

    @NestedConfigurationProperty
    private DoubaoConfig doubao;
}
