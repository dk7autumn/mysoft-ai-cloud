package com.mysoft.ai.platform.module.knowledge.service.impl;

import com.mysoft.ai.platform.module.knowledge.dao.api.KnowledgeDao;
import com.mysoft.ai.platform.module.knowledge.dao.entity.KnowledgeEntity;
import com.mysoft.ai.platform.module.knowledge.domain.convert.KnowledgeConvert;
import com.mysoft.ai.platform.module.knowledge.domain.model.KnowledgeModel;
import com.mysoft.ai.platform.module.knowledge.domain.vo.KnowledgeVO;
import com.mysoft.ai.platform.module.knowledge.service.api.KnowledgeService;
import com.mysoft.common.core.assist.Assert;
import com.mysoft.common.core.util.ObjectUtils;
import com.mysoft.common.token.UserContext;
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
 * 知识库服务实现类.
 *
 * @author wgq
 * @since 2026/3/18 9:45
 */
@Service
@Slf4j
@AllArgsConstructor
public class KnowledgeServiceImpl implements KnowledgeService {

    private final KnowledgeDao knowledgeDao;

    @Override
    public PageObject<KnowledgeModel> getPage(KnowledgeVO vo) {
        try {
            String name = ObjectUtils.getOrNull(vo.getName());
            Page<KnowledgeEntity> pageResult = knowledgeDao.selectPage(
                    name,
                    vo.getPage());
            List<KnowledgeEntity> content = pageResult.getContent();

            List<KnowledgeModel> result = content.stream()
                    .map(KnowledgeConvert.INSTANCE::toModel)
                    .collect(Collectors.toList());

            return PageObject.<KnowledgeModel>source(pageResult).setData(result);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }

    @Override
    public KnowledgeModel getInfoById(Long id) {
        try {
            Assert.notNull(id, "id is null");

            KnowledgeEntity entity = knowledgeDao.selectById(id);
            return KnowledgeConvert.INSTANCE.toModel(entity);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }

    @Override
    @Transactional
    public Boolean save(KnowledgeVO vo) {
        try {
            String name = vo.getName();
            Assert.notBlank(name, "数据集名称不能为空");
            vo.setUserId(UserContext.getUserId());
            vo.setType(1);

            KnowledgeEntity entity = KnowledgeConvert.INSTANCE.toEntity(vo);
            Long id = entity.getId();
            if (null != id) {
                KnowledgeEntity oldEntity = knowledgeDao.selectById(id);
                if (null != oldEntity) {
                    BaseAuditEntity.setEntityProperty(entity, oldEntity);
                }
            }
            knowledgeDao.save(entity);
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

            KnowledgeEntity entity = knowledgeDao.selectById(id);
            if (null == entity) {
                throw new PlatformException("不存在记录");
            }
            knowledgeDao.deleteById(id);
            return true;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }

}
