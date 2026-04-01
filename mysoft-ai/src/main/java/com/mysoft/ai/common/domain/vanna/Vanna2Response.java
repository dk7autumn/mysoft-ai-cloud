package com.mysoft.ai.common.domain.vanna;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * @author wgq
 * @since 2026/3/4 14:20
 */
@Getter
@Setter
public class Vanna2Response {
    private Boolean success;

    private String question;

    private String sql;

    private String tenant_id;

    private String request_id;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private Date timestamp;

    private Integer context_count;

    private String quality_metrics;

    private String error;

    private String prompt;
}
