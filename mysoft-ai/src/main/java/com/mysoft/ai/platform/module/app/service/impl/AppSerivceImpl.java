package com.mysoft.ai.platform.module.app.service.impl;


import com.mysoft.ai.platform.module.app.dao.api.AppDao;
import com.mysoft.ai.platform.module.app.dao.entity.AppEntity;
import com.mysoft.ai.platform.module.app.domain.convert.AppConvert;
import com.mysoft.ai.platform.module.app.domain.model.AppModel;
import com.mysoft.ai.platform.module.app.domain.vo.AppVO;
import com.mysoft.ai.platform.module.app.service.api.AppService;
import com.mysoft.common.core.assist.Assert;
import com.mysoft.common.core.util.ObjectUtils;
import com.mysoft.platform.exception.PlatformException;
import com.mysoft.platform.exception.WebApiException;
import com.mysoft.platform.query.PageObject;
import com.mysoft.platform.query.dao.entity.BaseAuditEntity;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * AppSerivceImpl
 *
 * @author wgq
 * @since 2026/1/28 14:05
 */
@Slf4j
@Service
@AllArgsConstructor
public class AppSerivceImpl implements AppService {

    private final AppDao appDao;

    @Override
    public Boolean save(AppVO appVO) {
        try {
            String name = appVO.getName();
            String code = appVO.getCode();
            String icon = appVO.getIcon();

            Assert.notBlank(name, "应用名称不能为空");

            AppEntity entity = AppConvert.INSTANCE.toEntity(appVO);
            Long id = entity.getId();

            if (null != id) {
                AppEntity oldEntity = appDao.selectById(id);
                if (null != oldEntity) {
                    BaseAuditEntity.setEntityProperty(entity, oldEntity);
                    // 确保 code不能被修改
                    entity.setCode(oldEntity.getCode());
                }
            } else {
                Assert.notBlank(icon, "应用编码不能为空");
                // 不校验名称
//                AppEntity appByName = appDao.selectByName(name);
//                Assert.isTrue(null != appByName, "应用名称已存在");
                AppEntity appByCode = appDao.selectByCode(code);
                Assert.isTrue(null != appByCode, "应用编码不能重复");
            }
            appDao.save(entity);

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
            AppEntity app = appDao.selectById(id);
            if (null != app) {
                appDao.deleteById(app.getId());
            }
            return true;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new WebApiException(e.getMessage());
        }
    }

    @Override
    public AppModel getById(Long id) {
        try {
            Assert.notNull(id, "id is null");
            AppEntity app = appDao.selectById(id);
            return AppConvert.INSTANCE.toModel(app);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new WebApiException(e.getMessage());
        }
    }

    @Override
    public PageObject<AppModel> getPage(AppVO vo) {
        try {
            String name = ObjectUtils.getOrNull(vo.getName());
            String code = ObjectUtils.getOrNull(vo.getCode());
            Page<AppEntity> pageResult = appDao.selectPage(name, code, vo.getPage());
            List<AppEntity> content = pageResult.getContent();

            List<AppModel> result = content.stream().map(AppConvert.INSTANCE::toModel).collect(Collectors.toList());

            return PageObject.<AppModel>source(pageResult).setData(result);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }

    @Override
    public List<AppModel> getList() {
        try {
            List<AppEntity> list = appDao.selectAll();
            return list.stream().map(AppConvert.INSTANCE::toModel).collect(Collectors.toList());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }
}
