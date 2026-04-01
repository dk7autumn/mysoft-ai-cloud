package com.mysoft.ai.platform.module.vanna.service;


import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.mysoft.ai.common.domain.vanna.Vanna2Response;
import com.mysoft.ai.common.domain.vanna.VannaAskRequest;
import com.mysoft.ai.common.domain.vanna.VannaFeedbackRequest;
import com.mysoft.ai.platform.module.feedback.service.api.FeedBackService;
import com.mysoft.ai.platform.module.vanna.constant.VannaConstants;
import com.mysoft.common.core.assist.Assert;
import com.mysoft.common.core.http.HttpClientUtils;
import com.mysoft.common.core.util.ObjectUtils;
import com.mysoft.common.token.UserContext;
import com.mysoft.platform.exception.PlatformException;
import com.mysoft.platform.exception.WebApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * vanna2服务.
 *
 * @author wgq
 * @since 2026/3/4 14:18
 */
@Service
@Slf4j
public class Vanna2Service {

    @Lazy
    @Autowired
    private FeedBackService feedBackService;

    @Value("${ai.vanna.api-key}")
    private String vannaApiKey;

    @Value("${ai.vanna.base-url}")
    private String baseUrl;

    @Value("${ai.vanna.debug}")
    private Boolean debug;

    public Vanna2Response requestAskVanna(String question) {
        Assert.notBlank(question, "查询问题不能为空!");
        Vanna2Response response = null;
        try {
            VannaAskRequest askRequestVo = new VannaAskRequest();
            askRequestVo.setQuestion(question);
            askRequestVo.setDebug(debug);
            String url = baseUrl + VannaConstants.API_V1_ASK;
            HttpHeaders httpHeaders = new HttpHeaders();
            httpHeaders.set(VannaConstants.X_API_KEY, vannaApiKey);
            response = HttpClientUtils.postJson(url, JSONObject.toJSONString(askRequestVo), httpHeaders, Vanna2Response.class);

            if (null == response) {
                throw new WebApiException("vanna调用失败，返回为null");
            }
            feedBackService.saveFeedbackRecord(response, question, UserContext.getUserId());
            log.debug("vanna调用结果：{}", JSON.toJSONString(response));

            if (!response.getSuccess()) {
                throw new WebApiException(response.getError());
            }

            return response;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }

    public boolean qualityFeedback(VannaFeedbackRequest request) {
        Assert.notNull(request, "反馈信息不能为空!");
        Assert.notBlank(request.getQuestion(), "问题不能为空!");
        Assert.notBlank(request.getGenerated_sql(), "生成的SQL不能为空!");

        String feedbackType = request.getFeedback_type();
        Assert.notBlank(feedbackType, "反馈类型不能为空!");
        if (!List.of("dislike", "like")
                .contains(feedbackType)) {
            throw new WebApiException("反馈类型只能为dislike或者like");
        }
        if ("dislike".equals(feedbackType)) {
            String correctSql = request.getCorrect_sql();
            Assert.notBlank(correctSql, "correctSql不能为空");
        }

        Integer rating = request.getRating();
        if (!ObjectUtils.isEmpty(rating)) {
            if (rating < 1 || rating > 5) {
                throw new WebApiException("星级只能是1-5星");
            }
        }

        String url = baseUrl + VannaConstants.API_V1_FEEDBACK;
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.set(VannaConstants.X_API_KEY, vannaApiKey);

        JSONObject jsonObject = HttpClientUtils.postJson(url, JSONObject.toJSONString(request), httpHeaders, JSONObject.class);
        if (ObjectUtils.isEmpty(jsonObject)) {
            throw new WebApiException("vanna调用失败，返回为null");
        }

        boolean success = jsonObject.getBoolean("success");
        if (!success) {
            String message = jsonObject.getString("message");
            log.debug("vanna提交反馈失败：{}", message);
            throw new WebApiException("提交反馈失败:" + message);
        }
        return true;
    }
}
