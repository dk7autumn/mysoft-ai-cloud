package com.mysoft.ai.platform.module.knowledge.dao.api;


import com.mysoft.ai.platform.module.knowledge.dao.entity.KnowledgeEntity;
import com.mysoft.platform.query.dao.api.BaseDao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * KnowledgeDao.
 *
 * @author wgq
 * @since 2026/3/18 9:45
 */
public interface KnowledgeDao extends BaseDao<KnowledgeEntity> {

    Page<KnowledgeEntity> selectPage(String name, Pageable pageable);
}
