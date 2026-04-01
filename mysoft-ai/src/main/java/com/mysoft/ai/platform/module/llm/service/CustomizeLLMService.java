package com.mysoft.ai.platform.module.llm.service;


import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.mysoft.ai.common.domain.LLMClientRequest;
import com.mysoft.ai.common.domain.QwenFileInfo;
import com.mysoft.ai.web.module.chat.constant.InferenceConstants;
import com.mysoft.common.core.http.HttpClientUtils;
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
import org.springframework.http.HttpHeaders;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 自定义LLM服务.
 *
 * @author wgq
 * @since 2026/3/24 14:03
 */
@Service
@Slf4j
public class CustomizeLLMService {

    @Value("${customize.llm.base-url}")
    private String llmBaseUrl;

    @Value("${customize.llm.api-key}")
    private String llmApiKey;

    @Value("${platform.oss.file-download-url}")
    private String fileDownloadUrl;

    private static final String CHAT_URL = "/chat/completions";
    private static final String CLASSIFY_URL = "/classify";
    private static final String WHISPER_URL = "/transcribe";
    private static final String OCR_URL = "/ocr";
    private static final String EMBEDING_URL = "/embeddings";


    private static final String CHAT_FILE_KEY_PREFIX = "chat:file:";
    private static final long CHAT_MEMORY_EXPIRE_TIME = 24L;

    private final WebClient webClient;
    private final ChatMemory chatMemory;
    private final RedisTemplate<String, Object> redisTemplate;

    public CustomizeLLMService(ChatMemory chatMemory, RedisTemplate<String, Object> redisTemplate) {
        this.chatMemory = chatMemory;
        this.redisTemplate = redisTemplate;
        HttpClient httpClient = HttpClient.create().option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 30 * 1000)
                .responseTimeout(Duration.ofSeconds(300));

        this.webClient = WebClient.builder().clientConnector(new ReactorClientHttpConnector(httpClient))
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(10 * 1024 * 1024)).build();
    }

    /**
     * 意图推理.
     */
    public String classify(String question) {
        JSONObject payload = new JSONObject();
        payload.put("text", question);
        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", "Bearer " + llmApiKey);
        JSONObject jsonObject = HttpClientUtils.postJson(llmBaseUrl + CLASSIFY_URL, JSONObject.toJSONString(payload), headers, JSONObject.class);
        String inference = InferenceConstants.GENERAL_CHAT;
        if (!ObjectUtils.isEmpty(jsonObject)) {
            String label = jsonObject.getString("label");
            if (!ObjectUtils.isEmpty(label)) {
                inference = label;
            }
        }
        return inference;
    }


    /**
     * 构建请求体.
     */
    private JSONObject buildPayload(LLMClientRequest request) {
        JSONObject payload = new JSONObject();

        if (!ObjectUtils.isEmpty(request.getStream()) && request.getStream()) {
            payload.put("stream", Boolean.TRUE);
        }
        JSONArray messages = new JSONArray();

        //系统消息
        if (!ObjectUtils.isEmpty(request.getSystemMessage())) {
            JSONObject systemMsg = new JSONObject();
            systemMsg.put("role", "system");
            systemMsg.put("content", request.getSystemMessage());
            messages.add(systemMsg);
        }
        //历史消息
        Boolean enableMemory = request.getEnableMemory();
        if (Boolean.TRUE.equals(enableMemory)) {
            List<Message> history = chatMemory.get(request.getConversationId(), 10);
            for (Message msg : history) {
                JSONObject historyItem = new JSONObject();

                String role = "user";
                if (msg instanceof org.springframework.ai.chat.messages.UserMessage) {
                    role = "user";
                } else if (msg instanceof org.springframework.ai.chat.messages.AssistantMessage) {
                    role = "assistant";
                } else if (msg instanceof org.springframework.ai.chat.messages.SystemMessage) {
                    role = "system";
                }

                historyItem.put("role", role);
                historyItem.put("content", msg.getText());
                messages.add(historyItem);
            }
        }
        //用户消息
        JSONObject userMsg = new JSONObject();
        userMsg.put("role", "user");

        //文档
        List<QwenFileInfo> currentFiles = request.getFilePaths();
        String conversationId = request.getConversationId();

        List<QwenFileInfo> finalFiles = this.prepareFilesToSend(conversationId, currentFiles, enableMemory);

        //保存本次文件
        if (enableMemory && !ObjectUtils.isEmpty(currentFiles)) {
            this.addFiles(conversationId, currentFiles);
        }

        if (!ObjectUtils.isEmpty(finalFiles)) {
            boolean hasImage = finalFiles.stream().anyMatch(QwenFileInfo::isImage);
            JSONArray contentList = new JSONArray();
            List<String> docUrls = new ArrayList<>();
            String token = UserContext.getToken();
            for (QwenFileInfo file : finalFiles) {
                String fullUrl = fileDownloadUrl + file.getFileId();
                fullUrl = fullUrl + "&token=" + token;
                if (file.isImage()) {
                    JSONObject imgObj = new JSONObject();
                    imgObj.put("type", "image_url");
                    JSONObject url = new JSONObject();
                    url.put("url", fullUrl);
                    imgObj.put("image_url", url);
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

            payload.put("model", "qwen2.5-vl");
        } else {
            //普通文本
            userMsg.put("content", request.getUserMessage());

            payload.put("model", "qwen3-32b");
        }

        messages.add(userMsg);
        payload.put("messages", messages);
        log.info("payload:{}", JSONObject.toJSONString(payload));
        return payload;
    }

    /**
     * 准备发送的文件.
     */
    private List<QwenFileInfo> prepareFilesToSend(String conversationId, List<QwenFileInfo> currentFiles, boolean enableMemory) {
        List<QwenFileInfo> allCandidates = new ArrayList<>();

        if (enableMemory) {
            allCandidates.addAll(this.getHistoryFiles(conversationId));
        }
        if (!ObjectUtils.isEmpty(currentFiles)) {
            allCandidates.addAll(currentFiles);
        }
        return allCandidates.stream().filter(Objects::nonNull).distinct()
                .collect(Collectors.collectingAndThen(Collectors.toList(), list -> {
                    if (list.size() > 10) {
                        return list.subList(list.size() - 10, list.size());
                    }
                    return list;
                }));
    }

    /**
     * 存入redis文件信息
     */
    private void addFiles(String conversationId, List<QwenFileInfo> files) {
        if (ObjectUtils.isEmpty(files)) {
            return;
        }
        String key = CHAT_FILE_KEY_PREFIX + conversationId;
        List<String> jsonList = files.stream().map(JSON::toJSONString).collect(Collectors.toList());
        redisTemplate.opsForList().rightPushAll(key, jsonList);
        redisTemplate.expire(key, CHAT_MEMORY_EXPIRE_TIME, TimeUnit.HOURS);
    }

    /**
     * 取出redis文件信息.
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

    /**
     * 普通通用问答.
     */
    public String generalChat(LLMClientRequest request) {
        JSONObject payload = buildPayload(request);
        String content = commonRequest(CHAT_URL, payload);
        if (Boolean.TRUE.equals(request.getEnableMemory()) && content != null) {
            try {
                String conversationId = request.getConversationId();
                if (conversationId != null) {
                    UserMessage userMessage = new UserMessage(request.getUserMessage());
                    AssistantMessage assistantMessage = new AssistantMessage(removeThinkTags(content));

                    chatMemory.add(conversationId, List.of(userMessage, assistantMessage));
                    log.debug("Conversation saved to memory for id: {}", conversationId);
                }
            } catch (Exception e) {
                log.error("Failed to save conversation to memory", e);
            }
        }
        return content;
    }

    /**
     * 流式返回通用问答.
     */
    public Flux<String> generalChatStream(LLMClientRequest request) {
        JSONObject payload = buildPayload(request);
        StringBuilder fullResponse = new StringBuilder();
        return commonRequestStream(CHAT_URL, payload, request, fullResponse);
    }

    /**
     * 流式返回通用问答(带回调)
     */
    public Flux<String> generalChatStream(LLMClientRequest request, Consumer<String> consumer) {
        StringBuilder streamData = new StringBuilder();
        return generalChatStream(request).doOnNext(streamData::append)
                .doFinally(signalType -> {
                    String allData = streamData.toString();
                    if (!allData.isBlank()) {
                        consumer.accept(allData);
                    }
                    log.debug("千问32b请请求结束：signalType={}", signalType);
                });
    }

    /**
     * http普通发送和解析.
     */
    public String commonRequest(String url, JSONObject payload) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", "Bearer " + llmApiKey);
        JSONObject jsonData = HttpClientUtils.postJson(llmBaseUrl + url, JSONObject.toJSONString(payload), headers, JSONObject.class);
        String content = "";
        if (jsonData.containsKey("choices")) {
            JSONArray choices = jsonData.getJSONArray("choices");
            content = choices.getJSONObject(0).getJSONObject("message").getString("content");
        }
        if (content != null && !content.isEmpty()) {
            content = removeThinkTags(content);
        }
        return content;
    }

    /**
     * 手动处理,去除think文字.
     */
    private String removeThinkTags(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        Pattern pattern = Pattern.compile("<think>[\\s\\S]*?</think>", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(text);
        String cleanedText = matcher.replaceAll("");
        return cleanedText.trim();
    }

    /**
     * 流式发送和解析.
     */
    public Flux<String> commonRequestStream(String url, JSONObject payload, LLMClientRequest request, StringBuilder fullResponse) {
        return webClient.post().uri(llmBaseUrl + url).header("Authorization", "Bearer " + llmApiKey)
                .header("X-DashScope-SSE", "enable").contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payload.toString()).retrieve().bodyToFlux(String.class).filter(data -> !data.isBlank())
                .filter(data -> !"[DONE]".equals(data)).map(jsonStr -> {
                    try {
                        JSONObject json = JSONObject.parseObject(jsonStr);
                        if (json.containsKey("choices")) {
                            JSONArray choices = json.getJSONArray("choices");
                            if (!choices.isEmpty()) {
                                String content = choices.getJSONObject(0).getJSONObject("delta").getString("content");
                                return content != null ? content : "";
                            }
                        }
                    } catch (Exception ignored) {
                    }
                    return "";
                }).filter(content -> !content.isEmpty()).doOnNext(content -> {
                    if (request.getEnableMemory()) {
                        fullResponse.append(content);
                    }
                }).doOnComplete(() -> {
                    if (Boolean.TRUE.equals(request.getEnableMemory()) && !fullResponse.isEmpty()) {
                        try {
                            String conversationId = request.getConversationId();
                            if (conversationId != null) {
                                UserMessage userMessage = new UserMessage(request.getUserMessage());
                                AssistantMessage assistantMessage = new AssistantMessage(removeThinkTags(fullResponse.toString()));

                                chatMemory.add(conversationId, List.of(userMessage, assistantMessage));
                                log.info("Stream conversation saved to memory for id: {}", conversationId);
                            }
                        } catch (Exception e) {
                            log.error("Failed to save stream conversation to memory", e);
                        }
                    }
                }).doOnError(e -> {
                });
    }

}
