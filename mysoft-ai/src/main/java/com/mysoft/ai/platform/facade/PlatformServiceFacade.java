package com.mysoft.ai.platform.facade;

import com.mysoft.ai.platform.module.app.service.api.AppService;
import com.mysoft.ai.platform.module.app.service.api.QuickQuestionService;
import com.mysoft.ai.platform.module.attachment.service.api.BizAttachmentService;
import com.mysoft.ai.platform.module.dataset.service.api.DataSetService;
import com.mysoft.ai.platform.module.datasource.SlaveDataSourceService;
import com.mysoft.ai.platform.module.datasource.service.api.DataSourceService;
import com.mysoft.ai.platform.module.datasource.service.api.DymaicQueryService;
import com.mysoft.ai.platform.module.feedback.service.api.FeedBackService;
import com.mysoft.ai.platform.module.knowledge.service.api.KnowledgeInfoService;
import com.mysoft.ai.platform.module.knowledge.service.api.KnowledgeService;
import com.mysoft.ai.platform.module.llm.client.QwenFileClient;
import com.mysoft.ai.platform.module.llm.service.CustomizeLLMService;
import com.mysoft.ai.platform.module.llm.service.LLMClientService;
import com.mysoft.ai.platform.module.oss.service.api.OssService;
import com.mysoft.ai.platform.module.permission.service.api.PermissionService;
import com.mysoft.ai.platform.module.vanna.service.Vanna2Service;
import com.mysoft.ai.platform.module.vanna.service.VannaService;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.stereotype.Service;

/**
 * facade模式：统一注入platform-service服务
 *
 * @author quyw
 * @since 2023/02/05
 */
@Service
@Getter
@AllArgsConstructor
public class PlatformServiceFacade {
    private final QwenFileClient qwenFileClient;
    private final LLMClientService lLMClientService;
    private final DataSourceService dataSourceService;
    private final DataSetService dataSetService;
    private final DymaicQueryService dymaicQueryService;
    private final OssService ossService;
    private final BizAttachmentService bizAttachmentService;
    private final AppService appService;
    private final QuickQuestionService quickQuestionService;
    private final PermissionService permissionService;
    private final FeedBackService feedBackService;
    private final VannaService vannaService;
    private final Vanna2Service vanna2Service;
    private final SlaveDataSourceService slaveDataSourceService;
    private final KnowledgeService knowledgeService;
    private final KnowledgeInfoService knowledgeInfoService;
    private final CustomizeLLMService customizeLLMService;
}
