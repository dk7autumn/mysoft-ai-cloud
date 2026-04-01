package com.mysoft.ai.platform.module.attachment.dao.api;

import com.mysoft.ai.platform.module.attachment.dao.entity.BizAttachmentEntity;
import com.mysoft.platform.query.dao.api.BaseDao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface BizAttachmentDao extends BaseDao<BizAttachmentEntity> {

    Page<BizAttachmentEntity> selectPage(String name, Pageable page);

    BizAttachmentEntity selectByFileId(String fileId);

    List<BizAttachmentEntity> selectByFileIds(List<String> fileIdList);

    List<BizAttachmentEntity> selectByBizObjectId(Long bizObjectId);
}
