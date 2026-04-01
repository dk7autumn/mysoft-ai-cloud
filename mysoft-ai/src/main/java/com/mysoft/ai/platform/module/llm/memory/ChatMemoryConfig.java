package com.mysoft.ai.platform.module.llm.memory;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;

/**
 * 会话记忆实现配置
 *
 * @author ququ
 * @since 2026-01-12
 */
@Configuration
@Slf4j
public class ChatMemoryConfig {

    @Bean
    public ChatMemory redisChatMemory(RedisTemplate<String, Object> redisTemplate) {
        return new RedisChatMemory(redisTemplate);
    }

}
