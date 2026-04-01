package com.mysoft.ai.web.module.chat.domain.vo.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 快速提问参数.
 *
 * @author wgq
 */
@Getter
@Setter
public class QuickQuestionVO {

    @Schema(title = "技能类型")
    private String skillType;
    
}
