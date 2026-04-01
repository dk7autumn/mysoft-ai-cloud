package com.mysoft.ai.common.domain.vanna;


import lombok.Data;

/**
 * vannna 问数请求实体.
 *
 * @author wgq
 */
@Data
public class VannaAskRequest {

    private String question;

    private Integer maxTokens = 1000;

    private Double temperature = 0.1;

    private boolean debug;
}
