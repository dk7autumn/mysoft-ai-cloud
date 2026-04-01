package com.mysoft.platform.query.dao.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 基础审计实体类
 */
@Getter
@Setter
public class BaseAuditEntity extends IdEntity {

    @TableField(value = "create_user_id", fill = FieldFill.INSERT)
    private String createUserId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_date", fill = FieldFill.INSERT)
    private LocalDateTime createDate;

    @TableField(value = "modify_user_id", fill = FieldFill.INSERT_UPDATE)
    private String modifyUserId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "modify_date", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime modifyDate;

    @TableField(value = "delete_mark")
    private Integer deleteMark = 0;

    @TableField(value = "enabled_mark")
    private Integer enabledMark = 1;

    @TableField(value = "rule_user_id", fill = FieldFill.INSERT)
    private String ruleUserId;

    public static void setEntityProperty(BaseAuditEntity target, BaseAuditEntity source) {
        if (null == source) {
            return;
        }

        IdEntity.setEntityProperty(target, source);

        target.setCreateDate(source.getCreateDate());
        target.setCreateUserId(source.getCreateUserId());
        target.setModifyDate(source.getModifyDate());
        target.setModifyUserId(source.getModifyUserId());
        target.setDeleteMark(source.getDeleteMark());
        target.setEnabledMark(source.getEnabledMark());
        target.setRuleUserId(source.getRuleUserId());
    }

}
