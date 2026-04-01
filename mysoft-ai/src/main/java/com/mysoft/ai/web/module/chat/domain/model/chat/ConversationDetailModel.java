package com.mysoft.ai.web.module.chat.domain.model.chat;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 返回前端会话详情.
 *
 * @author wgq
 */
@Getter
@Setter
public class ConversationDetailModel {
    private Long id;

    private String appCode;

    private String userId;

    private String title;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime modifyDate;

    private List<ConversationMessageModel> messages;
}
