package com.mysoft.ai.web.module.chat.service.api;

import com.mysoft.ai.web.module.chat.domain.model.chat.ConversationDetailModel;
import com.mysoft.ai.web.module.chat.domain.model.chat.ConversationModel;
import com.mysoft.ai.web.module.chat.domain.vo.chat.ConversationCreateVO;
import com.mysoft.ai.web.module.chat.domain.vo.chat.ConversationUpdateVO;

import java.util.List;

/**
 * 会话service.
 *
 * @author wgq
 */
public interface ConversationService {
    /**
     * 创建新会话.
     */
    ConversationModel create(ConversationCreateVO chatVo);

    /**
     * 获取当前用户所有的会话列表.
     */
    List<ConversationModel> getList();

    /**
     * 获取当前会话的所有消息(详情).
     */
    ConversationDetailModel getInfo(Long id);

    /**
     * 删除会话.
     */
    void delete(List<Long> ids);

    /**
     * 更新会话标题.
     */
    void updateTitle(ConversationUpdateVO vo);

    /**
     * 首次聊天.
     */
    void firstChat(Long conversationId, String question);
}
