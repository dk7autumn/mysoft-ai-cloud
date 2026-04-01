package com.mysoft.ai.platform.module.permission.service.impl;


import com.mysoft.ai.platform.module.permission.dao.api.PermissionDao;
import com.mysoft.ai.platform.module.permission.dao.entity.PermissionEntity;
import com.mysoft.ai.platform.module.permission.domain.convert.PermissionConvert;
import com.mysoft.ai.platform.module.permission.domain.model.PermissionModel;
import com.mysoft.ai.platform.module.permission.domain.vo.PermissionVO;
import com.mysoft.ai.platform.module.permission.service.api.PermissionService;
import com.mysoft.common.core.assist.Assert;
import com.mysoft.platform.exception.PlatformException;
import com.mysoft.platform.exception.WebApiException;
import com.mysoft.platform.query.PageObject;
import com.mysoft.platform.query.dao.entity.BaseAuditEntity;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * PermissionSerivceImpl.
 *
 * @author wgq
 * @since 2026/1/28 14:05
 */
@Slf4j
@Service
@AllArgsConstructor
public class PermissionSerivceImpl implements PermissionService {

    private final PermissionDao permissionDao;

    @Override
    public Boolean save(PermissionVO vo) {
        try {
            String tableName = vo.getTableName();
            String permission = vo.getPermission();

            Assert.notBlank(tableName, "表名 不能为空");
            Assert.notBlank(permission, "权限 不能为空");

            PermissionEntity entity = PermissionConvert.INSTANCE.toEntity(vo);
            if (Objects.isNull(vo.getStatus())) {
                entity.setStatus(0);
            }
            Long id = entity.getId();
            if (null != id) {
                PermissionEntity oldEntity = permissionDao.selectById(id);
                if (null != oldEntity) {
                    BaseAuditEntity.setEntityProperty(entity, oldEntity);
                }
            } else {
                PermissionEntity appByName = permissionDao.selectByTableName(tableName);
                Assert.isTrue(null != appByName, "表名[" + tableName + "]对应权限已存在");
            }
            permissionDao.save(entity);
            return true;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new WebApiException(e.getMessage());
        }
    }

    @Override
    public Boolean deleteById(Long id) {
        try {
            Assert.notNull(id, "id is null");
            PermissionEntity app = permissionDao.selectById(id);
            if (null != app) {
                permissionDao.deleteById(app.getId());
            }
            return true;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new WebApiException(e.getMessage());
        }
    }

    @Override
    public PermissionModel getById(Long id) {
        try {
            Assert.notNull(id, "id is null");
            PermissionEntity app = permissionDao.selectById(id);
            return PermissionConvert.INSTANCE.toModel(app);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new WebApiException(e.getMessage());
        }
    }

    @Override
    public List<PermissionModel> getList(PermissionVO vo) {
        try {
            List<PermissionEntity> list = permissionDao.selectAll(vo.getAppCode(), vo.getTableName(), vo.getStatus());
            return list.stream().map(PermissionConvert.INSTANCE::toModel).collect(Collectors.toList());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }

    @Override
    public PageObject<PermissionModel> getPage(PermissionVO vo) {
        try {
            Page<PermissionEntity> pageResult = permissionDao.selectPage(vo.getAppCode(), vo.getTableName(), vo.getStatus(), vo.getPage());
            List<PermissionEntity> content = pageResult.getContent();

            List<PermissionModel> result = content.stream().map(PermissionConvert.INSTANCE::toModel).collect(Collectors.toList());

            return PageObject.<PermissionModel>source(pageResult).setData(result);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }
}
