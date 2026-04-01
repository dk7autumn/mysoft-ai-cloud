package com.mysoft.ai.platform.module.permission.dao.api;


import com.mysoft.ai.platform.module.permission.dao.entity.PermissionEntity;
import com.mysoft.platform.query.dao.api.BaseDao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * PermissionDao
 *
 * @author wgq
 * @since 2026/1/28 12:05
 */
public interface PermissionDao extends BaseDao<PermissionEntity> {

    PermissionEntity selectByTableName(String tableName);

    List<PermissionEntity> selectAll(String appCode, String tableName, Integer status);

    Page<PermissionEntity> selectPage(String appCode, String tableName, Integer status, Pageable pageable);

}
