package com.mysoft.ai.platform.module.vanna.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.mysoft.ai.platform.module.vanna.constant.VannaConstants;
import com.mysoft.ai.common.domain.vanna.VannaResponse;
import com.mysoft.ai.common.domain.vanna.VannaAskRequest;
import com.mysoft.common.core.assist.Assert;
import com.mysoft.common.core.http.HttpClientUtils;
import com.mysoft.platform.exception.WebApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * vanna服务实现.
 *
 * @author wgq
 */
@Service
@Slf4j
public class VannaService {

    @Value("${ai.vanna.api-key}")
    private String vannaApiKey;

    @Value("${ai.vanna.base-url}")
    private String baseUrl;

    public VannaResponse requestAskVanna(String question) {
        Assert.notBlank(question, "查询问题不能为空!");
        try {
            VannaAskRequest askRequestVo = new VannaAskRequest();
            askRequestVo.setQuestion(question);
            String url = baseUrl + VannaConstants.API_ASK;
            HttpHeaders httpHeaders = new HttpHeaders();
            httpHeaders.set(VannaConstants.X_API_KEY, vannaApiKey);
            VannaResponse response = HttpClientUtils.postJson(url, JSONObject.toJSONString(askRequestVo), httpHeaders, VannaResponse.class);

            if (null == response) {
                throw new WebApiException("vanna调用失败，返回为null");
            }

            log.debug("vanna调用结果：{}", JSON.toJSONString(response));

            if (!Objects.equals("success", response.getStatus())) {
                throw new WebApiException(response.getMessage());
            }

            return response;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new WebApiException(e.getMessage());
        }
    }
    
}
