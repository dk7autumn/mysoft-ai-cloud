package com.mysoft.ai.platform.module.datasource;

import com.mysoft.ai.platform.module.datasource.dao.api.DataSourceDao;
import com.mysoft.ai.platform.module.datasource.dao.entity.DataSourceEntity;
import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 动态数据源注册
 *
 * @author ququ
 * @since 2026-01-11
 */
@Component
@Slf4j
@AllArgsConstructor
public class DynamicDataSourceRegister {

    private final DynamicDataSourceManager dynamicDataSourceManager;
    private final DataSourceDao dataSourceDao;

    @PostConstruct
    public void initDataSources() {
        log.debug("开始初始化动态数据源...");
        try {
            List<DataSourceEntity> dataSourceList = dataSourceDao.selectAll();
            for (DataSourceEntity dataSource : dataSourceList) {
                // 数据源保存时候进行参数校验，此处不校验
                String dataSourceId = dataSource.getId().toString();
                String userName = dataSource.getUsername();
                String password = dataSource.getPassword();
                String jdbcUrl = dataSource.getUrl();
                String driverClass = dataSource.getDriverClass();
                dynamicDataSourceManager.addDataSource(dataSourceId, userName, password, jdbcUrl, driverClass);
            }
        } catch (Exception e) {
            log.error("初始化动态数据源失败", e);
            throw new IllegalArgumentException("数据源初始化失败", e);
        }
    }
}
