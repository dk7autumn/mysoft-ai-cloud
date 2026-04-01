package com.mysoft.ai.platform.module.llm.client;


import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.mysoft.ai.common.domain.LLMClientRequest;
import com.mysoft.ai.common.domain.QwenFileInfo;
import com.mysoft.ai.platform.module.llm.client.api.LLMClient;
import com.mysoft.ai.platform.module.llm.config.LLMProperties;
import com.mysoft.ai.platform.module.llm.enums.LLMType;
import com.mysoft.common.core.util.ObjectUtils;
import com.mysoft.common.token.UserContext;
import io.netty.channel.ChannelOption;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * 解析公网可访问地址的千问客户端.
 *
 * @author wgq
 * @since 2026/1/26 16:07
 */
@Slf4j
@Service
public class QwenDocTurboClient implements LLMClient {

    private static final String URL_TEXT_GENERATION = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation";
    private static final String URL_MULTIMODAL_GENERATION = "https://dashscope.aliyuncs.com/api/v1/services/aigc/multimodal-generation/generation";
    private static final String CHAT_FILE_KEY_PREFIX = "chat:file:";
    private static final long CHAT_MEMORY_EXPIRE_TIME = 24L;
    private static final String QWEN3_VL_PLUS = "qwen3-vl-plus";
    private static final String QWEN_DOC_TURBO = "qwen-doc-turbo";

    private final LLMProperties llmProperties;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ChatMemory chatMemory;
    private final WebClient webClient;

    @Value("${platform.oss.file-download-url}")
    private String fileDownloadUrl;


    @Override
    public LLMType getLlmType() {
        return LLMType.QWEN_TURBO;
    }

    @Override
    public String chat(LLMClientRequest request) {
        return "";
    }

    @Override
    public Flux<String> chatStream(LLMClientRequest request) {
        String conversationId = request.getConversationId();
        Boolean enableMemory = request.getEnableMemory();
        List<QwenFileInfo> currentFiles = request.getFilePaths();

        List<QwenFileInfo> finalFiles = this.prepareFilesToSend(conversationId, currentFiles, enableMemory);

        if (enableMemory && !currentFiles.isEmpty()) {
            this.addFiles(conversationId, currentFiles);
        }

        JSONObject payload = this.buildPayload(request, finalFiles);

        String modelName = payload.getString("model");
        String targetUrl = modelName.contains("vl") ? URL_MULTIMODAL_GENERATION : URL_TEXT_GENERATION;

        if (enableMemory) {
            chatMemory.add(conversationId, new UserMessage(request.getUserMessage()));
        }

        StringBuilder fullResponseBuilder = new StringBuilder();
        try {
            return webClient.post().uri(targetUrl)
                    .header("Authorization", "Bearer " + llmProperties.getQwen().getApiKey())
                    .header("X-DashScope-SSE", "enable")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(payload.toString()).retrieve()
                    .bodyToFlux(String.class).filter(data -> !data.isBlank())
                    .filter(data -> !"[DONE]".equals(data))
                    .map(jsonStr -> {
                        try {
                            JSONObject json = JSONObject.parseObject(jsonStr);
                            if (json.containsKey("output")) {
                                JSONObject output = json.getJSONObject("output");
                                if (output.containsKey("choices")) {
                                    JSONArray choices = output.getJSONArray("choices");
                                    if (!choices.isEmpty()) {
                                        String content;
                                        if (URL_TEXT_GENERATION.equals(targetUrl)) {
                                            content = choices.getJSONObject(0).getJSONObject("message").getString("content");
                                        } else {
                                            content = choices.getJSONObject(0).getJSONObject("message")
                                                    .getJSONArray("content").getJSONObject(0).getString("text");
                                        }
                                        return content != null ? content : "";
                                    }
                                }
                            }

                        } catch (Exception e) {
                        }
                        return "";
                    }).filter(content -> !content.isEmpty()).doOnNext(content -> {
                        if (enableMemory) {
                            fullResponseBuilder.append(content);
                        }
                    }).doOnComplete(() -> {
                        if (enableMemory && !fullResponseBuilder.isEmpty()) {
                            chatMemory.add(conversationId, new AssistantMessage(fullResponseBuilder.toString()));
                        }
                    })
                    .doOnError(e -> {
                    });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Flux<String> chatStream(LLMClientRequest request, Consumer<String> consumer) {
        log.info("开始分析文件：request={}", request);
        StringBuilder streamData = new StringBuilder();
        return chatStream(request)
                .doOnNext(streamData::append)
                .doFinally(signalType -> {
                    String allData = streamData.toString();
                    if (!allData.isBlank()) {
                        consumer.accept(allData);
                    }
                    log.debug("分析文件结束：signalType={}", signalType);
                });
    }

    public QwenDocTurboClient(LLMProperties llmProperties, RedisTemplate<String, Object> redisTemplate, ChatMemory chatMemory) {
        this.llmProperties = llmProperties;
        this.redisTemplate = redisTemplate;
        this.chatMemory = chatMemory;
        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 30 * 1000)
                .responseTimeout(Duration.ofSeconds(300));

        this.webClient = WebClient.builder()
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(10 * 1024 * 1024))
                .build();
    }

    /**
     * 构建请求内容.
     */
    private JSONObject buildPayload(LLMClientRequest request, List<QwenFileInfo> files) {
        boolean hasImage = files.stream().anyMatch(QwenFileInfo::isImage);

        String model = hasImage ? QWEN3_VL_PLUS : QWEN_DOC_TURBO;

        JSONObject payload = new JSONObject();
        payload.put("model", model);

        JSONObject input = new JSONObject();
        JSONArray messages = new JSONArray();

        // System Msg
        JSONObject systemMsg = new JSONObject();
        systemMsg.put("role", "system");
        systemMsg.put("content", request.getSystemMessage());
        messages.add(systemMsg);

        // History
        if (Boolean.TRUE.equals(request.getEnableMemory())) {
            List<Message> history = chatMemory.get(request.getConversationId(), 10);
            for (Message msg : history) {
                JSONObject historyItem = new JSONObject();
                historyItem.put("role", msg.getMessageType().getValue());
                historyItem.put("content", msg.getText());
                messages.add(historyItem);
            }
        }


        JSONObject userMsg = new JSONObject();
        userMsg.put("role", "user");
        JSONArray contentList = new JSONArray();

        List<String> docUrls = new ArrayList<>();
        String token = UserContext.getToken();
        for (QwenFileInfo file : files) {
            String fullUrl = fileDownloadUrl + file.getFileId();
            fullUrl = fullUrl + "&token=" + token;
            if (file.isImage()) {
                JSONObject imgObj = new JSONObject();
                imgObj.put("type", "image");
                imgObj.put("image", fullUrl);
                contentList.add(imgObj);
            } else {
                if (!hasImage) {
                    docUrls.add(fullUrl);
                }
            }
        }

        if (!docUrls.isEmpty() && !hasImage) {
            JSONObject docContent = new JSONObject();
            docContent.put("type", "doc_url");
            docContent.put("file_parsing_strategy", "auto");
            JSONArray urls = new JSONArray();
            urls.addAll(docUrls);
            docContent.put("doc_url", urls);
            contentList.add(docContent);
        }

        JSONObject textContent = new JSONObject();
        textContent.put("type", "text");
        textContent.put("text", request.getUserMessage());
        contentList.add(textContent);

        userMsg.put("content", contentList);

        messages.add(userMsg);

        input.put("messages", messages);
        payload.put("input", input);

        JSONObject parameters = new JSONObject();
        parameters.put("incremental_output", true);
        payload.put("parameters", parameters);

        return payload;
    }

    private List<QwenFileInfo> prepareFilesToSend(String conversationId, List<QwenFileInfo> currentFiles, boolean enableMemory) {
        List<QwenFileInfo> allCandidates = new ArrayList<>();

        if (enableMemory) {
            allCandidates.addAll(this.getHistoryFiles(conversationId));
        }
        if (!ObjectUtils.isEmpty(currentFiles)) {
            allCandidates.addAll(currentFiles);
        }
        return allCandidates.stream()
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.collectingAndThen(Collectors.toList(), list -> {
                    if (list.size() > 10) {
                        return list.subList(list.size() - 10, list.size());
                    }
                    return list;
                }));
    }

    /**
     * 存入文件信息
     */
    private void addFiles(String conversationId, List<QwenFileInfo> files) {
        if (ObjectUtils.isEmpty(files)) {
            return;
        }
        String key = CHAT_FILE_KEY_PREFIX + conversationId;
        List<String> jsonList = files.stream()
                .map(JSON::toJSONString)
                .collect(Collectors.toList());
        redisTemplate.opsForList().rightPushAll(key, jsonList);
        redisTemplate.expire(key, CHAT_MEMORY_EXPIRE_TIME, TimeUnit.HOURS);
    }

    /**
     * 取出文件信息.
     */
    private List<QwenFileInfo> getHistoryFiles(String conversationId) {
        String key = CHAT_FILE_KEY_PREFIX + conversationId;
        List<Object> jsonList = redisTemplate.opsForList().range(key, 0, -1);
        assert jsonList != null;
        List<String> collect = jsonList.stream().map(Object::toString).toList();
        if (ObjectUtils.isEmpty(jsonList)) {
            return Collections.emptyList();
        }
        return collect.stream()
                .map(json -> {
                    try {
                        return JSON.parseObject(json, QwenFileInfo.class);
                    } catch (Exception e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
}
