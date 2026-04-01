package com.mysoft.ai.platform.module.datasource.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mysoft.ai.platform.module.datasource.dao.api.DataSourceDao;
import com.mysoft.ai.platform.module.datasource.dao.entity.DataSourceEntity;
import com.mysoft.ai.platform.module.datasource.dao.mapper.DataSourceMapper;
import com.mysoft.platform.query.dao.impl.BaseDaoImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class DataSourceDaoImpl extends BaseDaoImpl<DataSourceEntity> implements DataSourceDao {

    private final DataSourceMapper mapper;

    public DataSourceDaoImpl(DataSourceMapper mapper) {
        super(mapper);
        this.mapper = mapper;
    }

    @Override
    public Page<DataSourceEntity> selectPage(String name, String type, Pageable pageable) {
        QueryWrapper<DataSourceEntity> wrapper = new QueryWrapper<>();
        wrapper.like(name != null && !name.isBlank(), "name", name);
        wrapper.like(type != null && !type.isBlank(), "type", type);
        return selectPage(wrapper, pageable);
    }

}
