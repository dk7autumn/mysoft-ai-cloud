package com.mysoft.ai.platform.module.qdrant.vo;


import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * @author wgq
 * @since 2026/3/3 10:41
 */
@Getter
@Setter
public class VectorSearchResult {
    private String id;
    private float score;
    // 关联的业务属性（元数据）
    private Map<String, Object> payload;
}
