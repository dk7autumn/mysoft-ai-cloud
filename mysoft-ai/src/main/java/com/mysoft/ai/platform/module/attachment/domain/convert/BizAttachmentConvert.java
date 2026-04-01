package com.mysoft.ai.platform.module.attachment.domain.convert;


import com.mysoft.ai.platform.module.attachment.dao.entity.BizAttachmentEntity;
import com.mysoft.ai.platform.module.attachment.domain.model.BizAttachmentModel;
import com.mysoft.common.core.util.ObjectUtils;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.Map;

/**
 * BizAttachmentConvert.
 *
 * @author wgq
 * @since 2026/1/26 9:34
 */
@Mapper
public interface BizAttachmentConvert {
    BizAttachmentConvert INSTANCE = Mappers.getMapper(BizAttachmentConvert.class);

    BizAttachmentModel toModel(BizAttachmentEntity entity);

    BizAttachmentEntity toEntity(BizAttachmentModel model);

    default BizAttachmentModel toModel(Map<String, Object> map) {
        map = ObjectUtils.convertKeysToCamelCase(map);
        BizAttachmentModel model = new BizAttachmentModel();

        model.setId(ObjectUtils.getLong(map.get("id")));
        model.setCreateUserId(map.get("createUserId").toString());
        model.setCreateUserName(ObjectUtils.getString(map.get("createUserName")));
        model.setCreateDate(ObjectUtils.getLocalDateTime(map.get("createDate")));
        model.setModifyUserId(map.get("modifyUserId").toString());
        model.setModifyUserName(ObjectUtils.getString(map.get("modifyUserName")));
        model.setModifyDate(ObjectUtils.getLocalDateTime(map.get("modifyDate")));
        model.setDeleteMark(ObjectUtils.getInteger(map.get("deleteMark")));
        model.setEnabledMark(ObjectUtils.getInteger(map.get("enabledMark")));
        model.setRuleUserId(map.get("ruleUserId").toString());
        model.setRuleUserName(ObjectUtils.getString(map.get("ruleUserName")));
//        model.setTenantId((map.get("tenantId").toString());

        model.setFileId(ObjectUtils.getString(map.get("fileId")));
        model.setName(ObjectUtils.getString(map.get("name")));
        model.setSize(ObjectUtils.getLong(map.get("size")));
        model.setSuffix(ObjectUtils.getString(map.get("suffix")));
        model.setFolder(ObjectUtils.getString(map.get("folder")));
        model.setBizId(ObjectUtils.getLong(map.get("bizId")));
        model.setBizField(ObjectUtils.getString(map.get("bizField")));
        model.setBizTable(ObjectUtils.getString(map.get("bizTable")));

        return model;
    }
}
