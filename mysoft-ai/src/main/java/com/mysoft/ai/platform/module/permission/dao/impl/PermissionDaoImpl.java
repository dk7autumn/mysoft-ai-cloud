package com.mysoft.ai.platform.module.permission.dao.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mysoft.ai.platform.module.permission.dao.api.PermissionDao;
import com.mysoft.ai.platform.module.permission.dao.entity.PermissionEntity;
import com.mysoft.ai.platform.module.permission.dao.mapper.PermissionMapper;
import com.mysoft.common.core.util.ObjectUtils;
import com.mysoft.platform.query.CustomQueryWrapper;
import com.mysoft.platform.query.dao.impl.BaseDaoImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * PermissionDaoImpl.
 *
 * @author wgq
 * @since 2026/1/28 12:04
 */
@Service
public class PermissionDaoImpl extends BaseDaoImpl<PermissionEntity> implements PermissionDao {
    private final PermissionMapper mapper;

    public PermissionDaoImpl(PermissionMapper mapper) {
        super(mapper);
        this.mapper = mapper;
    }

    @Override
    public PermissionEntity selectByTableName(String tableName) {
        LambdaQueryWrapper<PermissionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PermissionEntity::getTableName, tableName);
        return mapper.selectOne(wrapper);
    }

    @Override
    public List<PermissionEntity> selectAll(String appCode, String tableName, Integer status) {
        LambdaQueryWrapper<PermissionEntity> wrapper = CustomQueryWrapper.tenantLambda();
        wrapper.eq(!ObjectUtils.isBlank(appCode), PermissionEntity::getAppCode, appCode);
        wrapper.eq(!ObjectUtils.isBlank(tableName), PermissionEntity::getTableName, tableName);
        wrapper.eq(ObjectUtils.isEmpty(status), PermissionEntity::getStatus, status);
        return mapper.selectList(wrapper);
    }

    @Override
    public Page<PermissionEntity> selectPage(String appCode, String tableName, Integer status, Pageable pageable) {
        LambdaQueryWrapper<PermissionEntity> wrapper = CustomQueryWrapper.tenantLambda();
        wrapper.eq(appCode != null && !appCode.isBlank(), t -> "app_code", appCode);
        wrapper.eq(tableName != null && !tableName.isBlank(), t -> "table_name", tableName);
        wrapper.eq(status != null, PermissionEntity::getStatus, status);
        return selectPage(wrapper, pageable);
    }
}
