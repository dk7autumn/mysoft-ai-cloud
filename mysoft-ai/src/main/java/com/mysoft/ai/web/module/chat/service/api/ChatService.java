package com.mysoft.ai.web.module.chat.service.api;

import com.mysoft.ai.web.module.chat.domain.model.chat.VisualModel;
import com.mysoft.ai.web.module.chat.domain.vo.ai.ExecuteVO;
import com.mysoft.ai.web.module.chat.domain.vo.ai.ThinkQuestionVO;
import com.mysoft.platform.web.Result;
import reactor.core.publisher.Flux;

import java.util.Map;

/**
 * 聊天服务.
 *
 * @author wgq
 */
public interface ChatService {

    /**
     * 意图识别.
     */
    Flux<Result<Map<String, Object>>> thinkQuestion(ThinkQuestionVO thinkQuestionVO);

    /**
     * 执行,生成数据.
     */
    VisualModel executeOld(ExecuteVO executeVO);

    /**
     * 推理.
     */
    String inference(String question);

    /**
     * 聊天.
     */
    Flux<Result<Map<String, Object>>> think(ThinkQuestionVO vo);

    /**
     * 执行.
     */
    VisualModel execute(ExecuteVO executeVO);

    /**
     * 开放接口.
     */
    Flux<String> openChat(String question);
}
