package com.mysoft.ai.web.module.chat.controller;

import com.mysoft.ai.web.base.WebBaseController;
import com.mysoft.ai.web.module.chat.domain.model.chat.VisualModel;
import com.mysoft.ai.web.module.chat.domain.vo.ai.ExecuteVO;
import com.mysoft.ai.web.module.chat.domain.vo.ai.ThinkQuestionVO;
import com.mysoft.common.log.annotation.MethodLog;
import com.mysoft.platform.web.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.Map;
import java.util.Optional;

/**
 * ai聊天controller.
 *
 * @author wgq
 */
@RestController
@RequestMapping(value = "/ai/chat")
@MethodLog
@Tag(name = "Web-chat接口", description = "Web-chat接口")
public class ChatController extends WebBaseController {

    @Operation(summary = "问题思考或意图识别", description = "问题思考或意图识别")
    @PostMapping(value = "/thinkOld", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Result<Map<String, Object>>> thinkOld(@RequestBody ThinkQuestionVO thinkQuestionVO) {
        return this.getWebServiceFacade().getChatService().thinkQuestion(thinkQuestionVO);
    }

    @Operation(summary = "执行生成数据", description = "执行生成数据")
    @PostMapping("executeOld")
    public Result<Object> executeOld(@RequestBody ExecuteVO executeVO) {
        VisualModel execute = this.getWebServiceFacade().getChatService().executeOld(executeVO);
        return Result.ok(execute);
    }

    @Operation(summary = "推理", description = "推理")
    @PostMapping("/inference")
    public Result<Object> inference(@RequestBody Map<String, Object> params) {
        String question = Optional.ofNullable(params.get("question")).map(Object::toString).orElse(null);
        String inference = this.getWebServiceFacade().getChatService().inference(question);
        return Result.ok(inference);
    }

    @Operation(summary = "思考", description = "思考")
    @PostMapping(value = "/think", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Result<Map<String, Object>>> think(@RequestBody ThinkQuestionVO vo) {
        return this.getWebServiceFacade().getChatService().think(vo);
    }

    @Operation(summary = "执行", description = "执行")
    @PostMapping("/execute")
    public Result<Object> execute(@RequestBody ExecuteVO executeVO) {
        VisualModel execute = this.getWebServiceFacade().getChatService().execute(executeVO);
        return Result.ok(execute);
    }

    @Operation(summary = "开放对话", description = "开放对话")
    @PostMapping(value = "/openChat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> openChat(@RequestBody Map<String, Object> params) {
        String question = Optional.ofNullable(params.get("question")).map(Object::toString).orElse(null);
        return this.getWebServiceFacade().getChatService().openChat(question);
    }
}
