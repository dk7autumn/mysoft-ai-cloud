package com.mysoft.ai.platform.module.feedback.domain.vo;


import com.mysoft.platform.web.PageVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * FeedBackVO.
 *
 * @author wgq
 * @since 2026/1/28 14:01
 */
@Getter
@Setter
public class FeedBackVO extends PageVO {

    private Long id;

    @Schema(title = "问题")
    private String question;

    @Schema(title = "生成sql")
    private String generatedSql;

    @Schema(title = "提示词")
    private String prompt;

    @Schema(title = "请求id")
    private String requestId;

    /**
     * 0:未反馈  1:已反馈
     */
    @Schema(title = "状态:(0:未反馈  1:已反馈)")
    private Integer status;

    @Schema(title = "反馈类型(0:点踩;1:点赞)")
    private Integer feedbackType;

    @Schema(title = "星级(1-5星)")
    private Integer rating;

    @Schema(title = "上下文数量")
    private Integer contextCount;

    @Schema(title = "正确sql(当 feedback_type=dislike 时必填)")
    private String correctSql;

    @Schema(title = "vanna租户id")
    private String vannaTenantId;
}
