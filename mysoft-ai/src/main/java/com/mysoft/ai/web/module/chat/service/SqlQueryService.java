package com.mysoft.ai.web.module.chat.service;


import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.mysoft.ai.common.domain.LLMClientRequest;
import com.mysoft.ai.common.domain.vanna.Vanna2Response;
import com.mysoft.ai.web.base.WebBaseService;
import com.mysoft.ai.web.module.chat.constant.ChatConstants;
import com.mysoft.ai.web.module.chat.domain.convert.ConversationMessageConvert;
import com.mysoft.ai.web.module.chat.domain.model.chat.ConversationMessageModel;
import com.mysoft.ai.web.module.chat.domain.model.chat.VisualModel;
import com.mysoft.ai.web.module.chat.domain.vo.ai.ExecuteVO;
import com.mysoft.ai.web.module.chat.domain.vo.chat.ConversationMessageVO;
import com.mysoft.ai.web.module.chat.service.api.ConversationMessageService;
import com.mysoft.common.core.assist.Assert;
import com.mysoft.common.core.util.ObjectUtils;
import com.mysoft.common.token.UserContext;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * @author wgq
 * @since 2026/3/24 11:47
 */
@Slf4j
@Service
@AllArgsConstructor
public class SqlQueryService extends WebBaseService {

    private final ConversationMessageService conversationMessageService;

    public Flux<String> think(String question, String messageId, Long conversationId) {
        String currentUserId = UserContext.getUserId();
        //保存问题
        Consumer<String> saveConsumer = data -> {
            UserContext.setUserId(currentUserId);
            ConversationMessageVO vo = new ConversationMessageVO();
            vo.setConversationId(conversationId);
            vo.setMessageId(messageId);
            vo.setContent(data);
            vo.setType(ChatConstants.TEXT_TYPE);
            vo.setRole("ai");
            conversationMessageService.saveMessage(vo);
        };

        LLMClientRequest llmClientRequest = LLMClientRequest.builder().enableMemory(false)
                .systemMessage(ChatConstants.THINK_QUESTION_PROMPT).userMessage(question)
                .conversationId(conversationId.toString()).build();
        return this.getPlatformServiceFacade().getCustomizeLLMService()
                .generalChatStream(llmClientRequest, saveConsumer);
    }

    public VisualModel execute(ExecuteVO executeVO) {
        Long conversationId = executeVO.getConversationId();
        String messageId = executeVO.getMessageId();

        Assert.notNull(conversationId, "conversationId 不能为空!");
        Assert.notBlank(messageId, "messageId 不能为空!");

        //请求vanna
        Vanna2Response vannaResponse = this.getPlatformServiceFacade().getVanna2Service()
                .requestAskVanna(executeVO.getQuestion());
        String originSql = vannaResponse.getSql();

        String sql = cleanSql(originSql);

        VisualModel visualModel = new VisualModel();
        visualModel.setSqlContent(sql);
        List<Map<String, Object>> maps = null;
        if (sql.startsWith("select") || sql.startsWith("SELECT")) {
            maps = this.getPlatformServiceFacade().getSlaveDataSourceService().queryFromSqlServer(sql);
        }

        String chartType = getChartType(executeVO);
        if (!ObjectUtils.isEmpty(maps)) {
            formatData(maps, executeVO, chartType, visualModel);
        }
        //保存可视化数据和sql
        ConversationMessageModel messageModel = conversationMessageService.selectByAiMessageId(messageId);
        if (messageModel != null) {
            messageModel.setVisualContent(ObjectUtils.isEmpty(visualModel) ? "" : JSONObject.toJSONString(visualModel.getData()));
            messageModel.setSqlContent(sql);
            messageModel.setType(ObjectUtils.isEmpty(visualModel) ? ChatConstants.TEXT_TYPE : chartType);
            ConversationMessageVO messageVo = ConversationMessageConvert.INSTANCE.toVo(messageModel);
            conversationMessageService.saveMessage(messageVo);
        }
        return visualModel;
    }


    /**
     * 清洗sql.
     */
    private String cleanSql(String sql) {
        return sql.replace("```sql", "").replace("```", "").replace(";", "").trim();
    }


    /**
     * 推理图片类型.
     */
    private String getChartType(ExecuteVO executeVO) {
        LLMClientRequest llmClientRequest = LLMClientRequest.builder().enableMemory(false)
                .systemMessage(ChatConstants.THINK_QUESTION_SHOW_CHART_TYPEPROMPT).userMessage(executeVO.getQuestion())
                .conversationId(executeVO.getConversationId().toString()).build();
        String chartType = this.getPlatformServiceFacade().getCustomizeLLMService().generalChat(llmClientRequest);
        log.info("ai推断出最终结果展示:{}", chartType);
        if (!ObjectUtils.isBlank(chartType)) {
            if (chartType.contains(ChatConstants.CHART_PIE_TYPE)) {
                return ChatConstants.CHART_PIE_TYPE;
            } else if (chartType.contains(ChatConstants.CHART_BAR_TYPE)) {
                return ChatConstants.CHART_BAR_TYPE;
            } else if (chartType.contains(ChatConstants.CHART_LINE_TYPE)) {
                return ChatConstants.CHART_LINE_TYPE;
            } else if (chartType.contains(ChatConstants.TABLE_TYPE)) {
                return ChatConstants.TABLE_TYPE;
            }
        }
        return ChatConstants.CHART_BAR_TYPE;
    }


    /**
     * 格式化数据.
     */
    private void formatData(List<Map<String, Object>> maps, ExecuteVO executeVO, String chartType, VisualModel model) {
        log.info("查询数据库得到:{}", JSONObject.toJSONString(maps));
        if (ChatConstants.TABLE_TYPE.equals(chartType)) {
            //转成表格数据格式
            LLMClientRequest llmClientRequest = LLMClientRequest.builder().enableMemory(true)
                    .systemMessage(ChatConstants.DATA_2_TABLE_JSON_PROMPT).userMessage(JSONObject.toJSONString(maps))
                    .conversationId(executeVO.getConversationId().toString()).build();

            String content = this.getPlatformServiceFacade().getCustomizeLLMService().generalChat(llmClientRequest);
            log.info("方法[formatData]格式化数据table后为:{}", content);
            JSONObject json = JSONObject.parseObject(content);
            JSONArray array = JSONArray.of(json);
            model.setData(array);
            model.setContentType(ChatConstants.TABLE_TYPE);
        } else if (ChatConstants.CHART_PIE_TYPE.equals(chartType)) {
            //转成chart-pie数据格式
            LLMClientRequest llmClientRequest = LLMClientRequest.builder().enableMemory(true)
                    .systemMessage(ChatConstants.DATA_2_CHART_PIE_PROMPT).userMessage(JSONObject.toJSONString(maps))
                    .conversationId(executeVO.getConversationId().toString()).build();

            String content = this.getPlatformServiceFacade().getCustomizeLLMService().generalChat(llmClientRequest);

            log.info("方法[formatData]格式化数据chart-pie后为:{}", content);
            JSONArray array = JSONArray.parseArray(content);
            model.setData(array);
            model.setContentType(ChatConstants.CHART_PIE_TYPE);
        } else {
            //创建模版
            PromptTemplate pt = new PromptTemplate(ChatConstants.DATA_2_CHART_PROMPT);
            Prompt prompt = pt.create(Map.of("T_Y_P_E", chartType));

            LLMClientRequest llmClientRequest = LLMClientRequest.builder().enableMemory(true)
                    .systemMessage(prompt.toString()).userMessage(JSONObject.toJSONString(maps))
                    .conversationId(executeVO.getConversationId().toString()).build();

            String content = this.getPlatformServiceFacade().getCustomizeLLMService().generalChat(llmClientRequest);

            log.info("方法[formatData]格式化数据chart后为:{}", content);
            JSONObject json = JSONObject.parseObject(content);
            JSONArray array = JSONArray.of(json);
            model.setData(array);
            model.setContentType(chartType);
        }
    }

}
