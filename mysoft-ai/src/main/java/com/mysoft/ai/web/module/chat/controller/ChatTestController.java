package com.mysoft.ai.web.module.chat.controller;

import com.mysoft.ai.common.domain.LLMClientRequest;
import com.mysoft.ai.platform.base.PlatformBaseController;
import com.mysoft.common.core.util.IdUtils;
import com.mysoft.common.core.util.ObjectUtils;
import com.mysoft.common.log.annotation.MethodLog;
import com.mysoft.platform.web.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.Map;

@Tag(name = "Web-chat接口", description = "Web-chat接口")
@RestController
@RequestMapping(value = "/ai/test")
@MethodLog
@Slf4j
public class ChatTestController extends PlatformBaseController {

    @Operation(summary = "对话测试", description = "对话测试")
    @PostMapping(value = "/chat")
    public Result<Object> chat(@RequestBody Map<String, Object> params) {
        String systemMessage = ObjectUtils.getString(params.get("systemMessage"));
        String userMessage = ObjectUtils.getString(params.get("userMessage"));
        LLMClientRequest request = LLMClientRequest.builder()
                .systemMessage(systemMessage)
                .userMessage(userMessage)
                .conversationId("1")
                .enableMemory(true)
                .modelName("text-embedding-v3")
                .build();
        String result = this.getPlatformServiceFacade().getLLMClientService()
                .deepseek()
                .chat(request);
        return Result.ok(result);
    }

    @Operation(summary = "流式对话测试", description = "流式对话测试")
    @PostMapping(value = "/chatStream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Result<Map<String, Object>>> chatStream(@RequestBody Map<String, Object> params) {
        String systemMessage = ObjectUtils.getString(params.get("systemMessage"));
        String userMessage = ObjectUtils.getString(params.get("userMessage"));
        LLMClientRequest request = LLMClientRequest.builder()
                .systemMessage(systemMessage)
                .userMessage(userMessage)
                .conversationId("2")
                .build();

        String messageId = IdUtils.simpleUUID();
        return this.getPlatformServiceFacade().getLLMClientService()
                .qwen()
                .chatStream(request, data -> {
                    log.debug("收到数据ALL：{}", data);
                })
                .map(data -> {
                    Map<String, Object> result = Map.of("messageId", messageId, "data", data);
                    return Result.ok(result);
                })
                .onErrorResume(error -> {
                    return Flux.just(Result.error("系统异常"));
                });
    }

}