package com.mysoft.ai.platform.module.attachment.service.api;

import com.mysoft.ai.platform.module.attachment.domain.model.BizAttachmentModel;

import java.util.List;

/**
 * BizAttachmentService.
 *
 * @author wgq
 * @since 2026/1/26 9:39
 */
public interface BizAttachmentService {

    BizAttachmentModel save(BizAttachmentModel model);

    Boolean saveByBizObjectId(List<BizAttachmentModel> attachmentList, Long bizObjectId);

    BizAttachmentModel getInfoByFileId(String fileId);

    List<BizAttachmentModel> getInfoByFileIds(List<String> fileIds);

    List<BizAttachmentModel> getByBizObjectId(Long bizObjectId);

    Boolean deleteByBizObjectId(Long bizObjectId);

    Boolean deleteByFileId(String fileId);
}
