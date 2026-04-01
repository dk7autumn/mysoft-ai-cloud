package com.mysoft.ai.platform.module.app.dao.api;


import com.mysoft.ai.platform.module.app.dao.entity.QuickQuestionEntity;
import com.mysoft.platform.query.dao.api.BaseDao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * QuickQuestionDao.
 *
 * @author wgq
 * @since 2026/1/29 10:10
 */
public interface QuickQuestionDao extends BaseDao<QuickQuestionEntity> {

    List<QuickQuestionEntity> selectAllByCode(String appCode);

    Page<QuickQuestionEntity> selectPage(String appCode, Pageable pageable);
}
