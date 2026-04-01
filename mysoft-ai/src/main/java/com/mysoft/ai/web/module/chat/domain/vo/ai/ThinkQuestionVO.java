package com.mysoft.ai.web.module.chat.domain.vo.ai;

import com.mysoft.ai.common.domain.QwenFileInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * 意图识别参数.
 *
 * @author wgq
 */
@Getter
@Setter
public class ThinkQuestionVO {

    @Schema(title = "用户问题")
    @NotNull(message = "会话id不能为空")
    private String question;

    @Schema(title = "会话id")
    @NotNull(message = "会话id不能为空")
    private Long conversationId;

    @Schema(title = "消息id")
    private String messageId;

    @Schema(title = "appCode")
    private String appCode = "default";

    @Schema(title = "意图推理")
    private String inference;

    @Schema(title = "map<文件id:文件名> 集合")
    private List<QwenFileInfo> files = new ArrayList<>();
}
