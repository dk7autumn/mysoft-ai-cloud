package com.mysoft.ai.platform.module.app.domain.model;


import com.mysoft.ai.common.domain.model.BaseModel;
import lombok.Getter;
import lombok.Setter;

/**
 * QuickQuestionModel.
 *
 * @author wgq
 * @since 2026/1/28 12:10
 */
@Getter
@Setter
public class QuickQuestionModel extends BaseModel {
    private String question;

    private String appCode;
}
