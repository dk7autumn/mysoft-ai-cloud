package com.mysoft.ai.platform.module.attachment.dao.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mysoft.platform.query.dao.entity.BaseAuditEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName("ai_biz_attachment")
public class BizAttachmentEntity extends BaseAuditEntity {

    @TableField("file_id")
    private String fileId;

    @TableField("name")
    private String name;

    @TableField("size")
    private Long size;

    @TableField("suffix")
    private String suffix;

    @TableField("folder")
    private String folder;

    @TableField("biz_id")
    private Long bizId;

    @TableField("biz_field")
    private String bizField;

    @TableField("biz_table")
    private String bizTable;


}
