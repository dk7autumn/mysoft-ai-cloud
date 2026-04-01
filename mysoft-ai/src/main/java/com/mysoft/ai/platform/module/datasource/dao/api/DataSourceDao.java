package com.mysoft.ai.platform.module.datasource.dao.api;

import com.mysoft.ai.platform.module.datasource.dao.entity.DataSourceEntity;
import com.mysoft.platform.query.dao.api.BaseDao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DataSourceDao extends BaseDao<DataSourceEntity> {

    Page<DataSourceEntity> selectPage(String name, String type, Pageable page);

}
