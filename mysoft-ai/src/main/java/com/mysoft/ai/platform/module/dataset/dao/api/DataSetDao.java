package com.mysoft.ai.platform.module.dataset.dao.api;

import com.mysoft.ai.platform.module.dataset.dao.entity.DataSetEntity;
import com.mysoft.platform.query.dao.api.BaseDao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DataSetDao extends BaseDao<DataSetEntity> {

    Page<DataSetEntity> selectPage(String name, Pageable page);

}
