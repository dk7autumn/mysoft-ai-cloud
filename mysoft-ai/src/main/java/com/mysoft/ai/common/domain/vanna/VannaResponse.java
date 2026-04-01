package com.mysoft.ai.common.domain.vanna;

import lombok.Getter;
import lombok.Setter;

/**
 * vanna api响应实体.
 *
 * @author wgq
 */
@Getter
@Setter
public class VannaResponse {

    private String status;

    private String message;

    private String code;

    private AskDataModel data;

    private String clientId;

}
