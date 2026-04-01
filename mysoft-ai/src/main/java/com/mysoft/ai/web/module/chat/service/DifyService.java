package com.mysoft.ai.web.module.chat.service;

import com.alibaba.fastjson2.JSONObject;
import com.mysoft.ai.web.module.chat.constant.DifyConstants;
import com.mysoft.ai.web.module.chat.domain.model.dify.DifyModel;
import com.mysoft.ai.web.module.chat.domain.vo.dify.DifyVO;
import com.mysoft.common.core.assist.Assert;
import com.mysoft.common.core.http.HttpClientUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;

/**
 * dify服务实现类.
 *
 * @author wgq
 */
@Service
@Slf4j
public class DifyService {

    @Value("${ai.dify.base-url}")
    private String baseUrl;

    public DifyModel requestDify(String question, String conversationId, String apiKey) {
        Assert.notBlank(question, "参数异常:查询问题不能为空!");
        Assert.notBlank(conversationId, "参数异常:会话id不能为空!");
        Assert.notBlank(apiKey, "参数异常:apiKey不能为空!");

        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.set("Authorization", apiKey);

        DifyVO difyVO = new DifyVO();
        difyVO.setInputs(new Object());
        difyVO.setQuery(question);
        difyVO.setResponse_mode("blocking");
        difyVO.setUser(conversationId);
        String url = baseUrl + DifyConstants.CHAT_MESSAGES_URL;

        DifyModel difyModel = HttpClientUtils.postJson(url, JSONObject.toJSONString(difyVO), httpHeaders, DifyModel.class);
        log.info("请求dify最终结果:{}", JSONObject.toJSONString(difyModel));
        return difyModel;
    }
    
}
