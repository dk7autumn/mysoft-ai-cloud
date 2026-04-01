package com.mysoft.ai.web.module.chat.service.impl;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.mysoft.ai.common.domain.LLMClientRequest;
import com.mysoft.ai.common.domain.QwenFileInfo;
import com.mysoft.ai.common.domain.vanna.Vanna2Response;
import com.mysoft.ai.platform.module.attachment.domain.model.BizAttachmentModel;
import com.mysoft.ai.platform.module.dataset.domain.model.DataSetModel;
import com.mysoft.ai.platform.module.llm.client.api.LLMClient;
import com.mysoft.ai.platform.module.permission.domain.model.PermissionModel;
import com.mysoft.ai.platform.module.permission.domain.vo.PermissionVO;
import com.mysoft.ai.web.base.WebBaseService;
import com.mysoft.ai.web.module.chat.constant.ChatConstants;
import com.mysoft.ai.web.module.chat.constant.InferenceConstants;
import com.mysoft.ai.web.module.chat.domain.model.chat.VisualModel;
import com.mysoft.ai.web.module.chat.domain.vo.ai.ExecuteVO;
import com.mysoft.ai.web.module.chat.domain.vo.ai.ThinkQuestionVO;
import com.mysoft.ai.web.module.chat.domain.vo.chat.ConversationMessageVO;
import com.mysoft.ai.web.module.chat.service.GeneralChatService;
import com.mysoft.ai.web.module.chat.service.SqlQueryService;
import com.mysoft.ai.web.module.chat.service.api.ChatService;
import com.mysoft.ai.web.module.chat.service.api.ConversationMessageService;
import com.mysoft.ai.web.module.chat.service.api.ConversationService;
import com.mysoft.common.cache.redis.RedisHelper;
import com.mysoft.common.core.assist.Assert;
import com.mysoft.common.core.util.IdUtils;
import com.mysoft.common.core.util.ObjectUtils;
import com.mysoft.common.token.UserContext;
import com.mysoft.platform.exception.WebApiException;
import com.mysoft.platform.web.Result;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.expression.Alias;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.schema.Table;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.select.*;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * 聊天服务实现.
 *
 * @author wgq
 */
@Service
@Slf4j
@AllArgsConstructor
public class ChatServiceImpl extends WebBaseService implements ChatService {

    private final RedisHelper redisHelper;
    private final ConversationService conversationService;
    private final ConversationMessageService conversationMessageService;
    private final GeneralChatService generalChatService;
    private final SqlQueryService sqlQueryService;

    @Override
    public Flux<Result<Map<String, Object>>> thinkQuestion(ThinkQuestionVO thinkQuestionVO) {
        try {
            Long conversationId = thinkQuestionVO.getConversationId();
            String question = thinkQuestionVO.getQuestion();

            Assert.notNull(conversationId, "conversationId不能为空");
            Assert.notBlank(question, "question 能为空");

            String messageId = IdUtils.simpleUUID();
            List<QwenFileInfo> files = thinkQuestionVO.getFiles();
            //首次对话修改标题
            conversationService.firstChat(conversationId, question);
            //保存问题
            ConversationMessageVO messageSaveVO = new ConversationMessageVO();
            messageSaveVO.setConversationId(conversationId);
            messageSaveVO.setMessageId(messageId);
            messageSaveVO.setContent(question);
            messageSaveVO.setRole("user");
            messageSaveVO.setType(ChatConstants.TEXT_TYPE);
            if (!ObjectUtils.isEmpty(files)) {
                messageSaveVO.setFiles(JSONObject.toJSONString(files));
                validFile(files);
            }
            conversationMessageService.saveMessage(messageSaveVO);
            String currentUserId = UserContext.getUserId();

            // 保存大模型回复的方法
            Consumer<String> saveConsumer = data -> {
                UserContext.setUserId(currentUserId);
                ConversationMessageVO vo = new ConversationMessageVO();
                vo.setConversationId(conversationId);
                vo.setMessageId(messageId);
                vo.setContent(data);
                vo.setRole("ai");
                vo.setType(ChatConstants.TEXT_TYPE);
                conversationMessageService.saveMessage(vo);
            };

            //默认
            LLMClient llm = this.getPlatformServiceFacade().getLLMClientService().deepseek();
            String appCode = thinkQuestionVO.getAppCode();
            Flux<String> result = Flux.just();
            if (ChatConstants.DEFAULT_ANSEER_TYPE.equals(appCode)) {
                if (!ObjectUtils.isEmpty(files)) {
                    llm = this.getPlatformServiceFacade().getLLMClientService().qwenTurbo();
                    //分析
                    LLMClientRequest llmClientRequest = LLMClientRequest.builder()
                            .enableMemory(false).systemMessage(ChatConstants.DEFAULT_PROMPT)
                            .userMessage(thinkQuestionVO.getQuestion()).conversationId(conversationId.toString())
                            .filePaths(files)
                            .build();
                    result = llm.chatStream(llmClientRequest, saveConsumer);
                } else {
                    LLMClientRequest llmClientRequest = LLMClientRequest.builder()
                            .enableMemory(false).temperature(1.0).modelName(ChatConstants.QIAN_WEN_PLUS_MODEL)
                            .systemMessage(ChatConstants.DEFAULT_PROMPT).userMessage(thinkQuestionVO.getQuestion())
                            .conversationId(conversationId.toString())
                            .build();
                    result = llm.chatStream(llmClientRequest, saveConsumer);
                }
            } else if (ChatConstants.REPORT_ANSEER_TYPE.equals(appCode)) {
                LLMClientRequest llmClientRequest = LLMClientRequest.builder()
                        .enableMemory(false).temperature(1.0).modelName(ChatConstants.DEEPSEEK_MODEL)
                        .systemMessage(ChatConstants.REPORT_PROMPT).userMessage(thinkQuestionVO.getQuestion())
                        .conversationId(conversationId.toString())
                        .build();
                result = llm.chatStream(llmClientRequest, saveConsumer);
            } else if (ChatConstants.COUNT_ANSWER_TYPE.equals(appCode)) {
                LLMClientRequest llmClientRequest = LLMClientRequest.builder()
                        .enableMemory(false).temperature(1.2).modelName(ChatConstants.DEEPSEEK_MODEL)
                        .systemMessage(ChatConstants.THINK_QUESTION_PROMPT).userMessage(thinkQuestionVO.getQuestion())
                        .conversationId(conversationId.toString())
                        .build();
                result = llm.chatStream(llmClientRequest, saveConsumer);
            }
            return result.map(data -> {
                        Map<String, Object> map = Map.of("messageId", messageId, "data", data);
                        return Result.ok(map);
                    })
                    .onErrorResume(throwable -> {
                        log.error("大模型调用异常", throwable);
                        return Flux.just(Result.error("大模型调用异常"));
                    });
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return Flux.just(Result.error(e.getMessage()));
        }
    }

    @Override
    public VisualModel executeOld(ExecuteVO executeVO) {
        try {
            Long conversationId = executeVO.getConversationId();
            String messageId = executeVO.getMessageId();
            String appCode = executeVO.getAppCode();

            Assert.notNull(conversationId, "conversationId 不能为空!");
            Assert.notBlank(messageId, "messageId 不能为空!");
            Assert.notBlank(appCode, "appCode 不能为空!");

            if (ChatConstants.REPORT_TYPE.equals(appCode)) {
                String report = report(conversationId);
                VisualModel visualModel = new VisualModel();
                visualModel.setContentType(ChatConstants.TEXT_TYPE);
                visualModel.setContent(report);

                //保存记录
                ConversationMessageVO messageSaveVO = new ConversationMessageVO();
                messageSaveVO.setMessageId(messageId);
                messageSaveVO.setConversationId(conversationId);
                messageSaveVO.setContent(report);
                messageSaveVO.setRole("ai");
                messageSaveVO.setType(ChatConstants.TEXT_TYPE);
                conversationMessageService.saveMessage(messageSaveVO);
                return visualModel;
            }
            //调用vanna生成sql(第一版).
//            VannaResponse vannaResponse = this.getPlatformServiceFacade().getVannaService().requestAskVanna(executeVO.getQuestion());
//            String originSql = vannaResponse.getData().getSql();
            //调用vanna2生成sql(第二版)
            Vanna2Response vannaResponse = this.getPlatformServiceFacade().getVanna2Service()
                    .requestAskVanna(executeVO.getQuestion());
            String originSql = vannaResponse.getSql();

            String sql = cleanSql(originSql);
            VisualModel visualModel = new VisualModel();
            visualModel.setSqlContent(sql);
            List<Map<String, Object>> maps = null;
            if (sql.startsWith("select") || sql.startsWith("SELECT")) {
                //执行sql
                maps = this.getPlatformServiceFacade().getSlaveDataSourceService().queryFromSqlServer(sql);
            }
            String chartType = getChartType(executeVO);
            if (!ObjectUtils.isEmpty(maps)) {
                formatData(maps, executeVO, chartType, visualModel);
            }
            //保存可视化数据和sql
            ConversationMessageVO messageSaveVO = new ConversationMessageVO();
            messageSaveVO.setMessageId(executeVO.getMessageId());
            messageSaveVO.setConversationId(executeVO.getConversationId());
            messageSaveVO.setSqlContent(sql);
            messageSaveVO.setContent(ObjectUtils.isEmpty(visualModel) ? "" : JSONObject.toJSONString(visualModel.getData()));
            messageSaveVO.setRole("ai");
            messageSaveVO.setType(ObjectUtils.isEmpty(visualModel) ? ChatConstants.TEXT_TYPE : chartType);
            conversationMessageService.saveMessage(messageSaveVO);
            return visualModel;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new WebApiException("生成图表异常");
        }
    }

    @Override
    public String inference(String question) {
        Assert.notBlank(question, "问题 不能为空");
        try {
            //调用意图推理模型
            return this.getPlatformServiceFacade().getCustomizeLLMService().classify(question);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new WebApiException("意图推理异常!");
        }
    }

    @Override
    public Flux<Result<Map<String, Object>>> think(ThinkQuestionVO vo) {
        Long conversationId = vo.getConversationId();
        String question = vo.getQuestion();
        String inference = vo.getInference();

        Assert.notNull(inference, "inference 不能为空");
        Assert.notNull(conversationId, "conversationId不能为空");
        Assert.notBlank(question, "question 能为空");

        String messageId = IdUtils.simpleUUID();
        List<QwenFileInfo> files = vo.getFiles();
        //首次对话修改标题
        conversationService.firstChat(conversationId, question);
        //保存问题
        ConversationMessageVO messageSaveVO = new ConversationMessageVO();
        messageSaveVO.setConversationId(conversationId);
        messageSaveVO.setMessageId(messageId);
        messageSaveVO.setContent(question);
        messageSaveVO.setRole("user");
        messageSaveVO.setType(ChatConstants.TEXT_TYPE);
        if (!ObjectUtils.isEmpty(files)) {
            messageSaveVO.setFiles(JSONObject.toJSONString(files));
            validFile(files);
        }
        conversationMessageService.saveMessage(messageSaveVO);

        Flux<String> result = Flux.just();

        if (InferenceConstants.GENERAL_CHAT.equals(inference) || InferenceConstants.TRANSLATION.equals(inference)
                || InferenceConstants.UNKNOWN_INTENT.equals(inference)) {
            result = generalChatService.think(files, question, messageId, conversationId);
        } else if (InferenceConstants.SQL_QUERY.equals(inference) || InferenceConstants.REAL_ESTATE_QUERY.equals(inference)) {
            //调用 请求vanna部分
            result = sqlQueryService.think(question, messageId, conversationId);
        } else {
            //兜底 调用通用问答
            result = generalChatService.think(files, question, messageId, conversationId);
        }

        return result.map(data -> {
                    Map<String, Object> map = Map.of("messageId", messageId, "data", data);
                    return Result.ok(map);
                })
                .onErrorResume(throwable -> {
                    log.error("大模型调用异常", throwable);
                    return Flux.just(Result.error("大模型调用异常"));
                });
    }

    @Override
    public VisualModel execute(ExecuteVO executeVO) {
        String inference = executeVO.getInference();
        Assert.notBlank(inference, "inference 不能为空");
        if (InferenceConstants.SQL_QUERY.equals(inference) || InferenceConstants.REAL_ESTATE_QUERY.equals(inference)) {
            return sqlQueryService.execute(executeVO);
        }
        return null;
    }

    @Override
    public Flux<String> openChat(String question) {
        return generalChatService.openChat(question);
    }


    /**
     * 生成标题.
     */
    private String generateTitle(String conversationId, String question) {
        LLMClient deepSeek = this.getPlatformServiceFacade().getLLMClientService().deepseek();
        LLMClientRequest llmClientRequest = LLMClientRequest.builder()
                .enableMemory(false).modelName(ChatConstants.DEEPSEEK_MODEL)
                .systemMessage("请将以下用户输入总结为7个字以内的短标题，不要包含标点和多余解释")
                .userMessage(question)
                .conversationId(conversationId)
                .build();
        return deepSeek.chat(llmClientRequest);
    }

    private String getChartType(ExecuteVO executeVO) {
        LLMClient llm = this.getPlatformServiceFacade().getLLMClientService().deepseek();
        LLMClientRequest llmClientRequest = LLMClientRequest.builder()
                .enableMemory(false).temperature(0.0).modelName(ChatConstants.DEEPSEEK_MODEL)
                .systemMessage(ChatConstants.THINK_QUESTION_SHOW_CHART_TYPEPROMPT)
                .userMessage(executeVO.getQuestion())
                .conversationId(executeVO.getConversationId().toString())
                .build();
        String chartType = llm.chat(llmClientRequest);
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
    public void formatData(List<Map<String, Object>> maps, ExecuteVO executeVO, String chartType, VisualModel model) {
        log.info("查询数据库得到:{}", JSONObject.toJSONString(maps));
        LLMClient llm = this.getPlatformServiceFacade().getLLMClientService().deepseek();
        if (ChatConstants.TABLE_TYPE.equals(chartType)) {
            //转成表格数据格式
            LLMClientRequest llmClientRequest = LLMClientRequest.builder()
                    .enableMemory(true).temperature(0.0).modelName(ChatConstants.DEEPSEEK_MODEL)
                    .systemMessage(ChatConstants.DATA_2_TABLE_JSON_PROMPT)
                    .userMessage(JSONObject.toJSONString(maps))
                    .conversationId(executeVO.getConversationId().toString())
                    .build();
            String content = llm.chat(llmClientRequest);
            log.info("方法[formatData]格式化数据table后为:{}", content);
            JSONObject json = JSONObject.parseObject(content);
            JSONArray array = JSONArray.of(json);
            model.setData(array);
            model.setContentType(ChatConstants.TABLE_TYPE);
        } else if (ChatConstants.CHART_PIE_TYPE.equals(chartType)) {
            //转成chart-pie数据格式
            LLMClientRequest llmClientRequest = LLMClientRequest.builder()
                    .enableMemory(true).temperature(0.0).modelName(ChatConstants.DEEPSEEK_MODEL)
                    .systemMessage(ChatConstants.DATA_2_CHART_PIE_PROMPT)
                    .userMessage(JSONObject.toJSONString(maps))
                    .conversationId(executeVO.getConversationId().toString())
                    .build();
            String content = llm.chat(llmClientRequest);

            log.info("方法[formatData]格式化数据chart-pie后为:{}", content);
            JSONArray array = JSONArray.parseArray(content);
            model.setData(array);
            model.setContentType(ChatConstants.CHART_PIE_TYPE);
        } else {
            //创建模版
            PromptTemplate pt = new PromptTemplate(ChatConstants.DATA_2_CHART_PROMPT);
            Prompt prompt = pt.create(Map.of("T_Y_P_E", chartType));

            LLMClientRequest llmClientRequest = LLMClientRequest.builder()
                    .enableMemory(true).temperature(0.0).modelName(ChatConstants.DEEPSEEK_MODEL)
                    .systemMessage(prompt.toString())
                    .userMessage(JSONObject.toJSONString(maps))
                    .conversationId(executeVO.getConversationId().toString())
                    .build();
            String content = llm.chat(llmClientRequest);

            log.info("方法[formatData]格式化数据chart后为:{}", content);
            JSONObject json = JSONObject.parseObject(content);
            JSONArray array = JSONArray.of(json);
            model.setData(array);
            model.setContentType(chartType);
        }
    }

    /**
     * 清洗sql.
     */
    private String cleanSql(String sql) {
        return sql.replace("```sql", "").replace("```", "").replace(";", "").trim();
    }

    /**
     * 处理日报逻辑.
     */
    public String report(Long conversationId) {
        List<DataSetModel> list = this.getPlatformServiceFacade()
                .getDataSetService()
                .getListAll();
        if (!ObjectUtils.isEmpty(list)) {
            JSONObject jsonObject = new JSONObject();
            for (DataSetModel model : list) {
                //1:认购数据集;2:签约情况数据集;3:回款情况数据集
                List<Map<String, Object>> maps = this.getPlatformServiceFacade()
                        .getDataSetService()
                        .executeQuery(model.getId(), null);
                jsonObject.put(model.getName(), JSONObject.toJSONString(maps));
            }
            log.info("执行数据集结果:{}", jsonObject);
            //转成报表数据.
            LLMClient llm = this.getPlatformServiceFacade()
                    .getLLMClientService()
                    .deepseek();
            LLMClientRequest llmClientRequest = LLMClientRequest.builder()
                    .enableMemory(false)
                    .temperature(0.0)
                    .modelName(ChatConstants.DEEPSEEK_MODEL)
                    .systemMessage(ChatConstants.RENG_GOU_SHU_JU_FORMAT_PROMPT)
                    .userMessage(jsonObject.toString())
                    .conversationId(conversationId.toString())
                    .build();
            String chat = llm.chat(llmClientRequest);
            log.info("数据集转日报格式:{}", chat);
            return chat;
        }
        return "";
    }

    /**
     * 增加sql权限.
     */
    private String addPermissionSql(String appCode, String originSql, String userId) {
        try {
            Statement statement = CCJSqlParserUtil.parse(originSql);
            Select select = (Select) statement;
            PlainSelect plainSelect = (PlainSelect) select;
            //检查from后面第一个表的权限
            FromItem fromItem = plainSelect.getFromItem();
            addPermission(appCode, fromItem, plainSelect, userId);
            //检查join后面表的权限
            List<Join> joins = plainSelect.getJoins();
            if (!ObjectUtils.isEmpty(joins)) {
                for (Join join : joins) {
                    addPermission(appCode, join.getFromItem(), plainSelect, userId);
                }
            }
            return select.toString();
        } catch (JSQLParserException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 增加子查询,join表的权限.
     */
    private void addPermission(String appCode, FromItem fromItem, PlainSelect plainSelect, String userId) {
        if (fromItem instanceof Table table) {
            String tableName = table.getName();
            //此处是判断当前表是否要进行权限控制,暂时注释
            PermissionVO permissionVO = new PermissionVO();
            permissionVO.setStatus(1);
            permissionVO.setAppCode(appCode);
            List<PermissionModel> list = this.getPlatformServiceFacade().getPermissionService().getList(permissionVO);
            if (!ObjectUtils.isEmpty(list)) {
                Map<String, String> map = list.stream()
                        .collect(Collectors.toMap(
                                PermissionModel::getTableName,
                                PermissionModel::getPermission));
                if (!ObjectUtils.isEmpty(map) && map.containsKey(tableName)) {
                    Alias alias = table.getAlias();
                    String aliasName = alias != null ? alias.getName() : tableName;
                    //解析当前表的权限 条件  map<表名,权限条件>
                    String condition = map.get(tableName);
                    //模拟条件
                    Expression expression;
                    try {
                        expression = CCJSqlParserUtil.parseCondExpression(aliasName + "." + condition.replace("#{uid}", userId));
                    } catch (Exception e) {
                        log.error(e.getMessage(), e);
                        throw new WebApiException("拼接权限条件异常");
                    }
                    Expression where = plainSelect.getWhere();
                    if (where == null) {
                        plainSelect.setWhere(expression);
                    } else {
                        // 使用 AND 连接
                        plainSelect.setWhere(new AndExpression(where, expression));
                    }
                }
            }
        } else if (fromItem instanceof ParenthesedSelect parenthesedSelect) {
            PlainSelect plainSelectSub = parenthesedSelect.getPlainSelect();
            addPermission(appCode, plainSelectSub.getFromItem(), plainSelectSub, userId);
        }
    }

    /**
     * 文件校验.
     */
    private void validFile(List<QwenFileInfo> files) {
        List<String> fileIds = files.stream().map(QwenFileInfo::getFileId).toList();
        if (!ObjectUtils.isEmpty(fileIds) && fileIds.size() > 10) {
            throw new WebApiException("文件列表不能超过10个!");
        }
        List<String> suffixList = List.of(".xlsx", ".xls");
        List<BizAttachmentModel> list = this.getPlatformServiceFacade()
                .getBizAttachmentService()
                .getInfoByFileIds(fileIds);
        if (!ObjectUtils.isEmpty(list)) {
            for (BizAttachmentModel model : list) {
                String suffix = model.getSuffix();
//                if (suffixList.contains(suffix.toLowerCase())) {
//                    throw new WebApiException("不支持的文件格式: " + suffix);
//                }
                if (model.getSize() > 50 * 1024 * 1024) {
                    throw new WebApiException("文件 [" + model.getName() + "] 超过50MB限制!");
                }
            }
        }
    }
}
