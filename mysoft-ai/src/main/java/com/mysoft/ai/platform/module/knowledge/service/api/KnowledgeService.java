package com.mysoft.ai.platform.module.knowledge.service.api;

import com.mysoft.ai.platform.module.knowledge.domain.model.KnowledgeModel;
import com.mysoft.ai.platform.module.knowledge.domain.vo.KnowledgeVO;
import com.mysoft.platform.query.PageObject;

/**
 * 知识库服务接口.
 *
 * @author wgq
 * @since 2026/3/18 9:45
 */
public interface KnowledgeService {

    PageObject<KnowledgeModel> getPage(KnowledgeVO vo);

    KnowledgeModel getInfoById(Long id);

    Boolean save(KnowledgeVO vo);

    Boolean delete(Long id);

}
