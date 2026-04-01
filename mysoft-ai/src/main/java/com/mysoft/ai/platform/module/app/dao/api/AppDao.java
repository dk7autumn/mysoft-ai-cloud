package com.mysoft.ai.platform.module.app.dao.api;


import com.mysoft.ai.platform.module.app.dao.entity.AppEntity;
import com.mysoft.platform.query.dao.api.BaseDao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * AppDao.
 *
 * @author wgq
 * @since 2026/1/28 12:05
 */
public interface AppDao extends BaseDao<AppEntity> {

    AppEntity selectByName(String name);

    AppEntity selectByCode(String code);

    Page<AppEntity> selectPage(String name, String code, Pageable page);
}
