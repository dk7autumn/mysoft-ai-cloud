package com.mysoft.ai.platform.module.attachment.domain.model;


import com.mysoft.ai.common.domain.model.BaseModel;
import lombok.Getter;
import lombok.Setter;

/**
 * BizAttachmentModel.
 *
 * @author wgq
 * @since 2026/1/26 9:35
 */
@Getter
@Setter
public class BizAttachmentModel extends BaseModel {
    private String fileId;

    private String name;

    private Long size;

    private String suffix;

    private String folder;

    private Long bizId;

    private String bizField;

    private String bizTable;
}
