package com.mysoft.ai.web.module.chat.domain.model.chat;

import com.alibaba.fastjson2.JSONArray;
import lombok.Getter;
import lombok.Setter;

/**
 * 返回前端可视化模型.
 *
 * @author wgq
 */
@Getter
@Setter
public class VisualModel {
    private String content;

    private JSONArray data;

    // (line;pie,bar,table,text)
    private String contentType;

    private String sqlContent;
}
