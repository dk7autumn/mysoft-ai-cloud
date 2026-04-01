package com.mysoft.ai.web.module.chat.domain.vo.dify;

import lombok.Getter;
import lombok.Setter;

/**
 * 调用dify请求参数.
 *
 * @author wgq
 */
@Getter
@Setter
public class DifyVO {
    /**
     * 问题.
     */
    private String query;

    /**
     * 默认参数,可以为空.
     */
    private Object inputs;

    /**
     * 相应模式(阻塞式:blocking  流式:streaming)
     */
    private String response_mode;

    /**
     * 用户.
     */
    private String user;
}
