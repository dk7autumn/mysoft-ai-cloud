package com.mysoft.ai.platform.module.datasource.service.impl;

import com.baomidou.mybatisplus.extension.toolkit.JdbcUtils;
import com.mysoft.ai.platform.base.PlatformBaseService;
import com.mysoft.ai.platform.module.datasource.DriverClassUtil;
import com.mysoft.ai.platform.module.datasource.dao.api.DataSourceDao;
import com.mysoft.ai.platform.module.datasource.dao.entity.DataSourceEntity;
import com.mysoft.ai.platform.module.datasource.domain.convert.DataSourceConvert;
import com.mysoft.ai.platform.module.datasource.domain.model.DataSourceModel;
import com.mysoft.ai.platform.module.datasource.domain.vo.DataSourceVO;
import com.mysoft.ai.platform.module.datasource.service.api.DataSourceService;
import com.mysoft.common.core.assist.Assert;
import com.mysoft.common.core.util.ObjectUtils;
import com.mysoft.platform.exception.PlatformException;
import com.mysoft.platform.query.PageObject;
import com.mysoft.platform.query.dao.entity.BaseAuditEntity;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@Slf4j
@AllArgsConstructor
public class DataSourceServiceImpl extends PlatformBaseService implements DataSourceService {

    private final DataSourceDao dataSourceDao;

    @Override
    public PageObject<DataSourceModel> getPage(DataSourceVO vo) {
        try {
            String name = ObjectUtils.getOrNull(vo.getName());
            String type = ObjectUtils.getString(vo.getType());
            Page<DataSourceEntity> pageResult = dataSourceDao.selectPage(name, type, vo.getPage());
            List<DataSourceEntity> content = pageResult.getContent();

            List<DataSourceModel> result = content.stream()
                    .map(DataSourceConvert.INSTANCE::toModel)
                    .collect(Collectors.toList());

            return PageObject.<DataSourceModel>source(pageResult).setData(result);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }

    @Override
    public DataSourceModel getInfoById(Long id) {
        try {
            Assert.notNull(id, "id is null");

            DataSourceEntity entity = dataSourceDao.selectById(id);
            return DataSourceConvert.INSTANCE.toModel(entity);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }

    @Override
    @Transactional
    public Boolean save(DataSourceVO vo) {
        try {
            String username = vo.getUsername();
            String password = vo.getPassword();
            String jdbcUrl = vo.getUrl();

            Assert.notBlank(username, "username不能为空");
            Assert.notBlank(password, "password不能为空");
            Assert.notBlank(jdbcUrl, "jdbcUrl不能为空");

            String type = JdbcUtils.getDbType(jdbcUrl).getDb();
            String driverClass = DriverClassUtil.getDriverClass(jdbcUrl);

            Assert.notBlank(driverClass, "driverClass不能为空");
            Assert.notBlank(type, "type不能为空");

            DataSourceEntity entity = DataSourceConvert.INSTANCE.toEntity(vo);
            entity.setDriverClass(driverClass);
            entity.setType(type);

            Long id = entity.getId();
            if (null != id) {
                DataSourceEntity oldEntity = dataSourceDao.selectById(id);
                if (null != oldEntity) {
                    BaseAuditEntity.setEntityProperty(entity, oldEntity);
                }
            }
            DataSourceEntity saveEntity = dataSourceDao.save(entity);
            String dataSourceId = saveEntity.getId().toString();

            // 添加数据源
            this.getDynamicDataSourceManager().addDataSource(dataSourceId, username, password, jdbcUrl, driverClass);

            return true;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }

    @Override
    public Boolean delete(Long id) {
        try {
            Assert.notNull(id, "id is null");

            DataSourceEntity entity = dataSourceDao.selectById(id);
            if (null == entity) {
                throw new PlatformException("不存在记录");
            }
            dataSourceDao.deleteById(id);

            // 异步删除数据源
            CompletableFuture.runAsync(() -> {
                this.getDynamicDataSourceManager().removeDataSource(id.toString());
            });

            return true;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }

    @Override
    public Boolean test(DataSourceVO vo) {
        try {
            String username = vo.getUsername();
            String password = vo.getPassword();
            String jdbcUrl = vo.getUrl();

            Assert.notBlank(username, "username不能为空");
            Assert.notBlank(password, "password不能为空");
            Assert.notBlank(jdbcUrl, "jdbcUrl不能为空");

            String type = JdbcUtils.getDbType(jdbcUrl).getDb();
            String driverClass = DriverClassUtil.getDriverClass(jdbcUrl);

            Assert.notBlank(driverClass, "driverClass不能为空");
            Assert.notBlank(type, "type不能为空");

            // 测试数据源可连接性
            this.getDynamicDataSourceManager().testDataSource(username, password, jdbcUrl, driverClass);

            return true;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }

}
