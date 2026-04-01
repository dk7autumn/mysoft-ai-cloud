package com.mysoft.ai.platform.module.app.dao.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mysoft.ai.platform.module.app.dao.api.AppDao;
import com.mysoft.ai.platform.module.app.dao.entity.AppEntity;
import com.mysoft.ai.platform.module.app.dao.mapper.AppMapper;
import com.mysoft.platform.query.dao.impl.BaseDaoImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

/**
 * AppDaoImpl.
 *
 * @author wgq
 * @since 2026/1/28 12:04
 */
@Service
public class AppDaoImpl extends BaseDaoImpl<AppEntity> implements AppDao {
    private final AppMapper mapper;

    public AppDaoImpl(AppMapper mapper) {
        super(mapper);
        this.mapper = mapper;
    }

    @Override
    public AppEntity selectByName(String name) {
        LambdaQueryWrapper<AppEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppEntity::getName, name);
        return mapper.selectOne(wrapper);
    }

    @Override
    public AppEntity selectByCode(String code) {
        LambdaQueryWrapper<AppEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppEntity::getCode, code);
        return mapper.selectOne(wrapper);
    }

    @Override
    public Page<AppEntity> selectPage(String name, String code, Pageable pageable) {
        QueryWrapper<AppEntity> wrapper = new QueryWrapper<>();
        wrapper.like(name != null && !name.isBlank(), "name", name);
        wrapper.like(code != null && !code.isBlank(), "code", code);
        return selectPage(wrapper, pageable);
    }
}
