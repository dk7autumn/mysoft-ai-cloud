package com.mysoft.ai.web.module.chat.service.api;

import com.mysoft.ai.web.module.chat.domain.vo.chat.ConversationFileVO;

/**
 * 会话文件service.
 *
 * @author wgq
 */
public interface ConversationFileService {

    /**
     * 保存文件信息.
     */
    void saveFile(ConversationFileVO vo);
}
