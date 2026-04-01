package com.mysoft.ai.platform.module.knowledge.service.impl;


import com.mysoft.ai.platform.base.PlatformBaseService;
import com.mysoft.ai.platform.module.attachment.dao.api.BizAttachmentDao;
import com.mysoft.ai.platform.module.attachment.dao.entity.BizAttachmentEntity;
import com.mysoft.ai.platform.module.knowledge.dao.api.KnowledgeInfoDao;
import com.mysoft.ai.platform.module.knowledge.dao.entity.KnowledgeInfoEntity;
import com.mysoft.ai.platform.module.knowledge.domain.convert.KnowledgeInfoConvert;
import com.mysoft.ai.platform.module.knowledge.domain.model.KnowledgeInfoModel;
import com.mysoft.ai.platform.module.knowledge.domain.vo.KnowledgeInfoVO;
import com.mysoft.ai.platform.module.knowledge.service.api.KnowledgeInfoService;
import com.mysoft.common.core.assist.Assert;
import com.mysoft.common.core.util.ObjectUtils;
import com.mysoft.platform.exception.PlatformException;
import com.mysoft.platform.query.PageObject;
import com.mysoft.platform.query.dao.entity.BaseAuditEntity;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * KnowledgeInfoServiceImpl.
 *
 * @author wgq
 * @since 2026/3/18 16:29
 */
@Service
@Slf4j
@AllArgsConstructor
public class KnowledgeInfoServiceImpl extends PlatformBaseService implements KnowledgeInfoService {

    private final KnowledgeInfoDao knowledgeInfoDao;

    private final BizAttachmentDao bizAttachmentDao;

    @Override
    public PageObject<KnowledgeInfoModel> getPage(KnowledgeInfoVO vo) {
        try {
            String fileName = ObjectUtils.getOrNull(vo.getFileName());
            Integer status = ObjectUtils.getInteger(vo.getStatus());
            Page<KnowledgeInfoEntity> pageResult = knowledgeInfoDao.selectPage(fileName, status, vo.getPage());
            List<KnowledgeInfoEntity> content = pageResult.getContent();

            List<KnowledgeInfoModel> result = content.stream().map(KnowledgeInfoConvert.INSTANCE::toModel).collect(Collectors.toList());

            return PageObject.<KnowledgeInfoModel>source(pageResult).setData(result);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }

    @Override
    public com.baomidou.mybatisplus.extension.plugins.pagination.Page<KnowledgeInfoEntity> getPage2(KnowledgeInfoVO vo) {
        String fileName = ObjectUtils.getOrNull(vo.getFileName());
        Integer status = ObjectUtils.getInteger(vo.getStatus());
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<KnowledgeInfoEntity> page = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(vo.getLimit(), vo.getSize());
        return knowledgeInfoDao.selectPage2(fileName, status, page);
    }

    @Override
    public KnowledgeInfoModel getInfoById(Long id) {
        try {
            Assert.notNull(id, "id is null");

            KnowledgeInfoEntity entity = knowledgeInfoDao.selectById(id);
            KnowledgeInfoModel model = KnowledgeInfoConvert.INSTANCE.toModel(entity);
//            Map<String, Object> condition = new HashMap<>();
//            condition.put("document_id", entity.getFileId());
//            List<VectorSearchResult> vectors = qdrantService.findVectorsByFilter(entity.getKnowledgeId().toString(), condition, entity.getChunkCount());
//            model.setVectorResult(vectors);
            return model;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }


    @Override
    @Transactional
    public Boolean save(KnowledgeInfoVO vo) {
        try {
            String fileId = vo.getFileId();
            Assert.notNull(fileId, "文件id不能为空");
            Long knowledgeId = vo.getKnowledgeId();
            Assert.notNull(knowledgeId, "知识库id不能为空");

            BizAttachmentEntity attachment = bizAttachmentDao.selectByFileId(fileId);
            if (ObjectUtils.isEmpty(attachment)) {
                throw new PlatformException("文件不存在");
            }
            String fileName = attachment.getName();
            vo.setFileName(fileName);

//            String suffix = attachment.getSuffix();
//            String folder = attachment.getFolder();
//            InputStream inputStream = this.getOssService().downloadToStream(fileId + suffix, folder);
//
//            //解析文件
//            String content = FileParserUtil.parseFromStream(inputStream, attachment.getName());
//            if (ObjectUtils.isEmpty(content)) {
//                throw new PlatformException("文件解析为空!,无法保存");
//            }
//
//            List<String> chunks = qdrantService.splitText(content);
//            int chunkCount = chunks.size();
//            log.info("文档 [{}] 分块完成，共切分为 {} 块", fileName, chunkCount);
//            qdrantService.importDocument(knowledgeId.toString(), chunks, fileId, fileName);
//            vo.setChunkCount(chunkCount);
            KnowledgeInfoEntity entity = KnowledgeInfoConvert.INSTANCE.toEntity(vo);

            entity.setStatus(1);
            Long id = entity.getId();
            if (null != id) {
                KnowledgeInfoEntity oldEntity = knowledgeInfoDao.selectById(id);
                if (null != oldEntity) {
                    BaseAuditEntity.setEntityProperty(entity, oldEntity);
                }
            }
            knowledgeInfoDao.save(entity);
            return true;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }

    @Override
    public Boolean delete(Long id) {
        try {
            Assert.notNull(id, "id is null");

            KnowledgeInfoEntity entity = knowledgeInfoDao.selectById(id);
            if (null == entity) {
                throw new PlatformException("不存在记录");
            }
            knowledgeInfoDao.deleteById(id);
            return true;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }
}
