package com.mysoft.ai.platform.module.attachment.service.impl;


import com.mysoft.ai.platform.base.PlatformBaseService;
import com.mysoft.ai.platform.module.attachment.dao.api.BizAttachmentDao;
import com.mysoft.ai.platform.module.attachment.dao.entity.BizAttachmentEntity;
import com.mysoft.ai.platform.module.attachment.domain.convert.BizAttachmentConvert;
import com.mysoft.ai.platform.module.attachment.domain.model.BizAttachmentModel;
import com.mysoft.ai.platform.module.attachment.service.api.BizAttachmentService;
import com.mysoft.common.core.assist.Assert;
import com.mysoft.platform.exception.PlatformException;
import com.mysoft.platform.query.BatchSaveComparator;
import com.mysoft.platform.query.dao.entity.BaseAuditEntity;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * BizAttachmentServiceImpl.
 *
 * @author wgq
 * @since 2026/1/26 9:39
 */
@Service
@Slf4j
@AllArgsConstructor
public class BizAttachmentServiceImpl extends PlatformBaseService implements BizAttachmentService {

    private final BizAttachmentDao bizAttachmentDao;

    @Override
    public BizAttachmentModel save(BizAttachmentModel model) {
        try {
            if (null != model) {
                BizAttachmentEntity entity = BizAttachmentConvert.INSTANCE.toEntity(model);
                BizAttachmentEntity result = bizAttachmentDao.save(entity);
                return BizAttachmentConvert.INSTANCE.toModel(result);
            }
            return null;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }

    @Override
    public Boolean saveByBizObjectId(List<BizAttachmentModel> attachmentList, Long bizObjectId) {
        try {
            Assert.notNull(bizObjectId, "bizObjectId is null");

            List<BizAttachmentEntity> optList = attachmentList.stream()
                    .map(BizAttachmentConvert.INSTANCE::toEntity)
                    .collect(Collectors.toList());

            /*
             * 上传成功默认保存的没有bizObjectId
             * 全部删除时候optList为空
             */
            // 合并oldList1
            List<BizAttachmentEntity> oldList = new ArrayList<>();
            Set<String> fileIdSet = new HashSet<>();
            List<BizAttachmentEntity> oldList1 = bizAttachmentDao.selectByBizObjectId(bizObjectId);
            for (BizAttachmentEntity entity : oldList1) {
                if (fileIdSet.add(entity.getFileId())) {
                    oldList.add(entity);
                }
            }
            // 合并oldList2
            List<String> fileIdList = optList.stream()
                    .map(BizAttachmentEntity::getFileId)
                    .collect(Collectors.toList());
            if (!fileIdList.isEmpty()) {
                List<BizAttachmentEntity> oldList2 = bizAttachmentDao.selectByFileIds(fileIdList);
                for (BizAttachmentEntity entity : oldList2) {
                    if (fileIdSet.add(entity.getFileId())) {
                        oldList.add(entity);
                    }
                }
            }

            BatchSaveComparator<BizAttachmentEntity> object = BatchSaveComparator.getObject(
                    optList,
                    oldList,
                    BizAttachmentEntity::getFileId,
                    (item, old) -> {
                        BaseAuditEntity.setEntityProperty(item, old);
                        item.setBizId(bizObjectId);
                    }
            );
            List<BizAttachmentEntity> deleteList = object.getDeleteList();
            List<Long> deleteIds = new ArrayList<>();

            // 附件删除
            for (BizAttachmentEntity e : deleteList) {
                deleteIds.add(e.getId());
                String fileId = e.getFileId();
                String suffix = e.getSuffix();
                String folder = e.getFolder();
                this.getOssService().delete(fileId + suffix, folder);
            }

            // 文件记录删除
            bizAttachmentDao.deleteByIds(deleteIds);
            bizAttachmentDao.saveAll(object.getSaveList());

            return true;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }

    @Override
    public BizAttachmentModel getInfoByFileId(String fileId) {
        try {
            Assert.notBlank(fileId, "fileId is null");

            BizAttachmentEntity attachment = bizAttachmentDao.selectByFileId(fileId);

            return BizAttachmentConvert.INSTANCE.toModel(attachment);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }

    @Override
    public List<BizAttachmentModel> getInfoByFileIds(List<String> fileIds) {
        try {
            Assert.notEmpty(fileIds, "fileId is null");

            List<BizAttachmentEntity> list = bizAttachmentDao.selectByFileIds(fileIds);

            return list.stream()
                    .map(BizAttachmentConvert.INSTANCE::toModel)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }

    @Override
    public List<BizAttachmentModel> getByBizObjectId(Long bizObjectId) {
        try {
            Assert.notNull(bizObjectId, "bizObjectId is null");

            List<BizAttachmentEntity> list = bizAttachmentDao.selectByBizObjectId(bizObjectId);
            return list.stream()
                    .map(BizAttachmentConvert.INSTANCE::toModel)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }

    @Override
    public Boolean deleteByBizObjectId(Long bizObjectId) {
        try {
            Assert.notNull(bizObjectId, "bizObjectId is null");

            List<BizAttachmentEntity> list = bizAttachmentDao.selectByBizObjectId(bizObjectId);
            List<Long> ids = list.stream().map(BizAttachmentEntity::getId).collect(Collectors.toList());
            bizAttachmentDao.deleteByIds(ids);

            // 删除附件
            for (BizAttachmentEntity e : list) {
                String fileId = e.getFileId();
                String suffix = e.getSuffix();
                String folder = e.getFolder();
                this.getOssService().delete(fileId + suffix, folder);
            }
            return true;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }

    @Override
    public Boolean deleteByFileId(String fileId) {
        try {
            Assert.notBlank(fileId, "fileId is null");

            BizAttachmentEntity attachment = bizAttachmentDao.selectByFileId(fileId);
            if (null != attachment) {
                bizAttachmentDao.deleteById(attachment.getId());

                String suffix = attachment.getSuffix();
                String folder = attachment.getFolder();
                this.getOssService().delete(fileId + suffix, folder);
            }

            return true;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }
}
