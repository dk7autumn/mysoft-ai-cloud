package com.mysoft.ai.web.module.chat.domain.model.dify;

import lombok.Getter;
import lombok.Setter;

/**
 * dify返回结果.
 *
 * @author wgq
 */
@Getter
@Setter
public class DifyModel {
    private String event;

    private String task_id;

    private String id;

    private String message_id;

    private String conversation_id;

    private String mode;

    private String answer;

    private Long created_at;
}
