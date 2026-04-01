package com.mysoft.ai.platform.module.knowledge.service.api;


import com.mysoft.ai.platform.module.knowledge.dao.entity.KnowledgeInfoEntity;
import com.mysoft.ai.platform.module.knowledge.domain.model.KnowledgeInfoModel;
import com.mysoft.ai.platform.module.knowledge.domain.vo.KnowledgeInfoVO;
import com.mysoft.platform.query.PageObject;

/**
 * KnowledgeInfoService.
 *
 * @author wgq
 * @since 2026/3/18 16:29
 */
public interface KnowledgeInfoService {

    PageObject<KnowledgeInfoModel> getPage(KnowledgeInfoVO vo);

    com.baomidou.mybatisplus.extension.plugins.pagination.Page<KnowledgeInfoEntity> getPage2(KnowledgeInfoVO vo);

    KnowledgeInfoModel getInfoById(Long id);

    Boolean save(KnowledgeInfoVO vo);

    Boolean delete(Long id);
}
