package com.mysoft.ai.common.domain;

import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

import java.util.List;

/**
 * LLMRequest
 *
 * @author ququ
 * @since 2026-01-13
 */
@Getter
@Setter
@Builder
public class LLMClientRequest {

    private String modelName;
    private Double temperature;

    @Builder.Default
    private Boolean enableMemory = false;

    @NonNull
    private String systemMessage;
    @NonNull
    private String userMessage;

    private String conversationId;

    @Builder.Default
    private Boolean stream = false;

    private List<String> fileIds;

    private List<QwenFileInfo> filePaths;

}
