package com.mysoft.ai.platform.module.llm.memory;

import com.alibaba.fastjson2.JSONObject;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;

public class MessageConvert {

    public static String toJson(Message message) {
        if (null == message) {
            throw new IllegalArgumentException("Message cannot be null");
        }
        return JSONObject.toJSONString(message);
    }

    public static Message toMessage(String json) {
        if (null == json || json.isBlank()) {
            throw new IllegalArgumentException("Message JSON cannot be null");
        }
        JSONObject jsonObject = JSONObject.parseObject(json);
        String type = jsonObject.getString("messageType");
        String text = jsonObject.getString("text");

        if ("USER".equalsIgnoreCase(type)) {
            return new UserMessage(text);
        } else if ("SYSTEM".equalsIgnoreCase(type)) {
            return new SystemMessage(text);
        } else if ("ASSISTANT".equalsIgnoreCase(type)) {
            return new AssistantMessage(text);
        } else {
            throw new IllegalArgumentException("未知Message类型");
        }
    }

}
