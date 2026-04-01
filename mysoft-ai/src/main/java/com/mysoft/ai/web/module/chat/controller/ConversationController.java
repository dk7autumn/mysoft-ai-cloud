package com.mysoft.ai.web.module.chat.controller;

import com.mysoft.ai.web.base.WebBaseController;
import com.mysoft.ai.web.module.chat.domain.model.chat.ConversationDetailModel;
import com.mysoft.ai.web.module.chat.domain.model.chat.ConversationModel;
import com.mysoft.ai.web.module.chat.domain.vo.chat.ConversationCreateVO;
import com.mysoft.ai.web.module.chat.domain.vo.chat.ConversationUpdateVO;
import com.mysoft.common.log.annotation.MethodLog;
import com.mysoft.platform.web.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 会话controller.
 *
 * @author wgq
 */
@Tag(name = "Web-Conversation接口", description = "Web-Conversation接口")
@RestController
@RequestMapping(value = "/ai/conversation")
@MethodLog
public class ConversationController extends WebBaseController {

    @Operation(summary = "创建会话", description = "创建会话")
    @PostMapping("/createConversation")
    public Result<Object> createConversation(@RequestBody ConversationCreateVO chatVo) {
        ConversationModel conversationModel = this.getWebServiceFacade().getConversationService().create(chatVo);
        return Result.ok(conversationModel);
    }

    @Operation(summary = "获取当前用户所有的会话列表", description = "获取当前用户所有的会话列表")
    @PostMapping("/getConversationList")
    public Result<Object> getConversationList(@RequestBody Map<String, Object> params) {
        List<ConversationModel> list = this.getWebServiceFacade()
                .getConversationService()
                .getList();
        return Result.ok(list);
    }

    @Operation(summary = "获取当前会话的消息详情", description = "获取当前会话的消息详情")
    @PostMapping("/getConversationInfo")
    public Result<Object> getConversationInfo(@RequestBody Map<String, Object> params) {
        Long id = Optional.ofNullable(params.get("id"))
                .map(item -> Long.valueOf(item.toString()))
                .orElse(null);
        ConversationDetailModel res = this.getWebServiceFacade()
                .getConversationService()
                .getInfo(id);
        return Result.ok(res);
    }

    @Operation(summary = "删除会话", description = "删除会话")
    @PostMapping("/deleteConversation")
    public Result<Object> deleteConversation(@RequestBody Map<String, Object> params) {
        List<Long> ids = (List<Long>) params.get("ids");
        this.getWebServiceFacade()
                .getConversationService()
                .delete(ids);
        return Result.ok(true);
    }

    @Operation(summary = "更新会话", description = "更新会话")
    @PostMapping("/saveConversationTitle")
    public Result<Object> saveConversationTitle(@RequestBody @Valid ConversationUpdateVO vo) {
        this.getWebServiceFacade()
                .getConversationService()
                .updateTitle(vo);
        return Result.ok(null);
    }

}
