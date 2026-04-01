package com.mysoft.ai.platform.module.knowledge.dao.api;


import com.mysoft.ai.platform.module.knowledge.dao.entity.KnowledgeInfoEntity;
import com.mysoft.platform.query.dao.api.BaseDao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * knowledgeInfoDao接口.
 *
 * @author wgq
 * @since 2026/3/18 15:51
 */
public interface KnowledgeInfoDao extends BaseDao<KnowledgeInfoEntity> {

    KnowledgeInfoEntity selectByFileId(String fileId);

    Page<KnowledgeInfoEntity> selectPage(String fileName, Integer status, Pageable pageable);

    com.baomidou.mybatisplus.extension.plugins.pagination.Page<KnowledgeInfoEntity> selectPage2(String fileName, Integer status, com.baomidou.mybatisplus.extension.plugins.pagination.Page<KnowledgeInfoEntity> page);
}
