package com.mysoft.ai.common.domain.vanna;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * ask返回实体.
 * @author wgq
 */
@Getter
@Setter
public class AskDataModel {
    private String model;

    private String sql;

    private String source;

    private String question;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private Date timestamp;
}
