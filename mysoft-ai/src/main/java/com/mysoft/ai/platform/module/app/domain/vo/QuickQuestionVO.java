package com.mysoft.ai.platform.module.app.domain.vo;


import com.mysoft.platform.web.PageVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * QuickQuestionVO.
 *
 * @author wgq
 * @since 2026/1/28 14:01
 */
@Getter
@Setter
public class QuickQuestionVO extends PageVO {

    private Long id;

    @Schema(title = "问题")
    private String question;

    @Schema(title = "应用编码")
    private String appCode;
}
