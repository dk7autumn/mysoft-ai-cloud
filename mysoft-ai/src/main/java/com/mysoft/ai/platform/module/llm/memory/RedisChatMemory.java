package com.mysoft.ai.platform.module.llm.memory;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 基于 Redis 对话记忆实现
 *
 * @author ququ
 * @since 2026-01-12
 */
@Slf4j
public class RedisChatMemory implements ChatMemory {

    private static final long CHAT_MEMORY_EXPIRE_TIME = 24L;

    private static final int MAX_MEMORY_SIZE = 20;

    private final RedisTemplate<String, Object> redisTemplate;

    private static final String CHAT_MEMORY_KEY_PREFIX = "chat:memory:";

    public RedisChatMemory(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    private String buildRedisKey(String conversationId) {
        return CHAT_MEMORY_KEY_PREFIX + conversationId;
    }

    @Override
    public void add(String conversationId, Message message) {
        try {
            String key = buildRedisKey(conversationId);
            String json = MessageConvert.toJson(message);
            redisTemplate.opsForList().rightPush(key, json);
            redisTemplate.opsForList().trim(key, 0, MAX_MEMORY_SIZE - 1);
            redisTemplate.expire(key, CHAT_MEMORY_EXPIRE_TIME, TimeUnit.HOURS);
        } catch (Exception e) {
            log.error("Error serializing message: {}", e.getMessage(), e);
            throw new IllegalArgumentException("Failed to serialize message", e);
        }
    }

    @Override
    public void add(String conversationId, List<Message> messages) {
        if (messages == null || messages.isEmpty()) {
            return;
        }
        try {
            String key = buildRedisKey(conversationId);
            List<String> jsons = messages.stream()
                    .filter(Objects::nonNull)
                    .map(MessageConvert::toJson)
                    .toList();
            if (!jsons.isEmpty()) {
                redisTemplate.opsForList().rightPushAll(key, jsons.toArray());
                redisTemplate.opsForList().trim(key, 0, MAX_MEMORY_SIZE - 1);
                redisTemplate.expire(key, CHAT_MEMORY_EXPIRE_TIME, TimeUnit.HOURS);
            }
        } catch (Exception e) {
            log.error("Error serializing message: {}", e.getMessage(), e);
            throw new IllegalArgumentException("Failed to serialize message", e);
        }
    }

    @Override
    public List<Message> get(String conversationId, int lastN) {
        String key = buildRedisKey(conversationId);

        Long size = redisTemplate.opsForList().size(key);
        if (size == null || size == 0) {
            log.debug("No messages found for conversation: {}", conversationId);
            return Collections.emptyList();
        }

        long actualLastN = Math.min(lastN, size);
        long start = size - actualLastN;
        long end = size - 1;

        List<Object> list = redisTemplate.opsForList().range(key, start, end);
        if (null == list || list.isEmpty()) {
            return Collections.emptyList();
        }

        return list.stream()
                .map(t -> {
                    return MessageConvert.toMessage(t.toString());
                })
                .toList();
    }

//    @Override
//    public List<Message> get(String conversationId) {
//        String key = buildRedisKey(conversationId);
//
//        Long size = redisTemplate.opsForList().size(key);
//        if (size == null || size == 0) {
//            log.debug("No messages found for conversation: {}", conversationId);
//            return Collections.emptyList();
//        }
//
//        // 获取所有消息（从 0 到 size-1）
//        List<Object> list = redisTemplate.opsForList().range(key, 0, size - 1);
//        if (null == list || list.isEmpty()) {
//            return Collections.emptyList();
//        }
//
//        return list.stream()
//                .map(t -> MessageConvert.toMessage(t.toString()))
//                .toList();
//    }

    @Override
    public void clear(String conversationId) {
        String key = buildRedisKey(conversationId);
        redisTemplate.delete(key);
    }

}