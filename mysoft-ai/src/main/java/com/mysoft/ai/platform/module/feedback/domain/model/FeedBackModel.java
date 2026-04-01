package com.mysoft.ai.platform.module.feedback.domain.model;


import com.mysoft.ai.common.domain.model.BaseModel;
import lombok.Getter;
import lombok.Setter;

/**
 * FeedBackModel.
 *
 * @author wgq
 * @since 2026/1/28 12:10
 */
@Getter
@Setter
public class FeedBackModel extends BaseModel {

    private String question;

    private String generatedSql;

    private String prompt;

    /**
     * 0:未反馈  1:已反馈
     */
    private Integer status;

    private Integer contextCount;

    /**
     * 反馈类型，只能是 like 或 dislike
     */
    private Integer feedbackType;

    private Integer rating;

    private String correctSql;

    private String requestId;

    private String vannaTenantId;
}
