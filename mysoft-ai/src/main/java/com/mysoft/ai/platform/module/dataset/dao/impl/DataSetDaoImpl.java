package com.mysoft.ai.platform.module.dataset.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mysoft.ai.platform.module.dataset.dao.api.DataSetDao;
import com.mysoft.ai.platform.module.dataset.dao.entity.DataSetEntity;
import com.mysoft.ai.platform.module.dataset.dao.mapper.DataSetMapper;
import com.mysoft.platform.query.dao.impl.BaseDaoImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class DataSetDaoImpl extends BaseDaoImpl<DataSetEntity> implements DataSetDao {

    private final DataSetMapper mapper;

    public DataSetDaoImpl(DataSetMapper mapper) {
        super(mapper);
        this.mapper = mapper;
    }

    @Override
    public Page<DataSetEntity> selectPage(String name, Pageable pageable) {
        QueryWrapper<DataSetEntity> wrapper = new QueryWrapper<>();
        wrapper.like(name != null && !name.isBlank(), "name", name);
        return selectPage(wrapper, pageable);
    }

}
