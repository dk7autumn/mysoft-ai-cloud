package com.mysoft.ai.platform.module.feedback.dao.api;


import com.mysoft.ai.platform.module.feedback.dao.entity.FeedBackEntity;
import com.mysoft.platform.query.dao.api.BaseDao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * FeedBackDao
 *
 * @author wgq
 * @since 2026/1/28 12:05
 */
public interface FeedBackDao extends BaseDao<FeedBackEntity> {

    Page<FeedBackEntity> selectPage(Integer status, Integer feedbackType, Integer rating, String vannaTenantId, Pageable pageable);

}
