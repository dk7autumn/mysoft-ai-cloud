package com.mysoft.ai.web.module.chat.controller;


import com.mysoft.common.log.annotation.MethodLog;
import com.mysoft.ai.web.base.WebBaseController;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 消息controller.
 *
 * @author wgq
 */
@Tag(name = "Web-ConversationMessage接口", description = "Web-ConversationMessage接口")
@RestController
@RequestMapping(value = "/ai/conversation")
@MethodLog
public class ConversationMessageController extends WebBaseController {

//    @Operation(summary = "保存消息", description = "保存消息")
//    @PostMapping("/saveMessage")
//    public Result<Object> saveMessage(@RequestBody ConversationMessageSaveVO conversationMessageSaveVo) {
//        this.getWebServiceFacade().getConversationMessageService().saveMessage(conversationMessageSaveVo);
//        return Result.ok(null);
//    }
//
//    @Operation(summary = "获得消息id", description = "获得消息id")
//    @GetMapping("/getMessageId ")
//    public Result<Object> getMessageId(@RequestParam Long conversationId) {
//        String messageId = IdUtils.simpleUUID();
//        ConversationSaveVO vo = new ConversationSaveVO();
//        vo.setConversationId(conversationId);
//        vo.setMessageId(messageId);
//        this.getWebServiceFacade().getConversationMessageService().savePromptMessage(vo);
//        return Result.ok(IdUtils.simpleUUID());
//    }

}
