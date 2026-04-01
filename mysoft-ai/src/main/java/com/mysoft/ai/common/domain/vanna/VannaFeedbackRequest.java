package com.mysoft.ai.common.domain.vanna;


import lombok.Getter;
import lombok.Setter;

/**
 * vanna质量反馈请求实体.
 *
 * @author wgq
 * @since 2026/3/5 9:46
 */
@Getter
@Setter
public class VannaFeedbackRequest {
    /**
     * 问题.
     */
    private String question;

    /**
     * 生成的sql.
     */
    private String generated_sql;

    /**
     * 反馈类型(0:dislike,1:like)
     */
    private String feedback_type;

    /**
     * 星级(1-5星)
     */
    private Integer rating;

    /**
     * 正确sql.
     */
    private String correct_sql;
}
