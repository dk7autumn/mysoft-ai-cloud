package com.mysoft.ai.common.domain;


import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

/**
 * DoubaoMultimodalRequest.
 * @author wgq
 * @since 2026/1/22 11:18
 */
@Getter
@Setter
@Builder
public class DoubaoMultimodalRequest {

    /**
     * 用户提示词
     */
    private String prompt;

    /**
     * 要分析的图片文件列表
     */
    private List<MultipartFile> files = new ArrayList<>();

    /**
     * 模型名称（可选，默认使用配置中的模型）
     */
    private String modelName;

    /**
     * 温度参数（可选）
     */
    private Double temperature;

    /**
     * 是否启用流式响应
     */
    private boolean stream = false;

    /**
     * 最大文件处理等待时间（秒）
     */
    private Integer fileProcessingTimeout;

    /**
     * 系统提示词（可选）
     */
    private String systemPrompt;
}
