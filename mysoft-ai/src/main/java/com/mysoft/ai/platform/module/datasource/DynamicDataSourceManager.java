package com.mysoft.ai.platform.module.datasource;

import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.toolkit.JdbcUtils;
import com.mysoft.common.core.assist.Assert;
import com.mysoft.common.core.util.ObjectUtils;
import com.mysoft.platform.exception.PlatformException;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.TimeUnit;

/**
 * 动态数据源管理
 *
 * @author ququ
 * @since 2026-01-10
 */
@Component
@Slf4j
public class DynamicDataSourceManager {

    @Resource
    private DynamicRoutingDataSource dynamicRoutingDataSource;

    public boolean hasExistDataSource(String dataSourceId) {
        return dynamicRoutingDataSource.getDataSources().containsKey(dataSourceId);
    }

    /**
     * 动态添加数据源
     */
    public void addDataSource(String dataSourceId, String username, String password, String jdbcUrl, String driverClass) {
        try {
            Assert.notBlank(dataSourceId, "dataSourceId不能为空");
            Assert.notBlank(username, "username不能为空");
            Assert.notBlank(password, "password不能为空");
            Assert.notBlank(jdbcUrl, "jdbcUrl不能为空");
            Assert.notBlank(driverClass, "driverClass不能为空");

            DriverClassUtil.isDriverClassAvailable(driverClass);

            /*
             * 如果数据源已经存在则先删除，确保新的配置完全能够覆盖旧的配置
             * 注意：如果当前数据源正在使用，可能会导致业务中断
             */
            if (hasExistDataSource(dataSourceId)) {
                log.debug("数据源 {} 已存在，正在重新创建...", dataSourceId);
                boolean removed = removeDataSource(dataSourceId);
                if (!removed) {
                    throw new PlatformException("无法移除已存在的数据源 " + dataSourceId);
                }
            }

            // 创建 HikariDataSource 配置
            HikariDataSource dataSource = new HikariDataSource();
            dataSource.setJdbcUrl(jdbcUrl);
            dataSource.setUsername(username);
            dataSource.setPassword(password);
            dataSource.setDriverClassName(driverClass);

            // 设置连接池名称
            dataSource.setPoolName("HikariPool-" + dataSourceId);
            // 最小空闲连接数，相当于 minIdle
            dataSource.setMinimumIdle(10);
            // 最大连接数，相当于 maxActive
            dataSource.setMaximumPoolSize(100);
            // 连接超时时间，相当于 maxWait
            dataSource.setConnectionTimeout(60000);
            // 空闲连接超时时间，相当于 minEvictableIdleTimeMillis
            dataSource.setIdleTimeout(300000);
            // 连接最大生命周期
            dataSource.setMaxLifetime(1800000);

            // 验证超时时间
            dataSource.setValidationTimeout(5000);
            // 泄漏检测阈值
            dataSource.setLeakDetectionThreshold(60000);

            // 自动提交
            dataSource.setAutoCommit(true);
            // 读写模式
            dataSource.setReadOnly(false);
            // 初始化 SQL
            dataSource.setConnectionInitSql(null);

            // 数据库类型特定的验证查询
            DbType dbType = JdbcUtils.getDbType(jdbcUrl);
            if (dbType == DbType.ORACLE) {
                dataSource.setConnectionTestQuery("SELECT 1 FROM DUAL");
            } else if (dbType == DbType.DB2) {
                dataSource.setConnectionTestQuery("select 1 from sysibm.sysdummy1");
            } else {
                dataSource.setConnectionTestQuery("SELECT 1");
            }

            // 缓存预编译语句
            dataSource.addDataSourceProperty("cachePrepStmts", "true");
            // 预编译语句缓存大小
            dataSource.addDataSourceProperty("prepStmtCacheSize", "250");
            // 预编译语句长度限制
            dataSource.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            // 使用服务器端预编译
            dataSource.addDataSourceProperty("useServerPrepStmts", "true");
            dataSource.addDataSourceProperty("useLocalSessionState", "true");
            dataSource.addDataSourceProperty("rewriteBatchedStatements", "true");
            dataSource.addDataSourceProperty("cacheResultSetMetadata", "true");
            dataSource.addDataSourceProperty("cacheServerConfiguration", "true");
            dataSource.addDataSourceProperty("elideSetAutoCommits", "true");
            // 关闭维护时间统计（性能优化）
            dataSource.addDataSourceProperty("maintainTimeStats", "false");

            // 注册到动态数据源
            dynamicRoutingDataSource.addDataSource(dataSourceId, dataSource);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException("添加数据源失败" + e.getMessage());
        }
    }

    public Boolean testDataSource(String username, String password, String jdbcUrl, String driverClass) {
        Assert.notBlank(username, "username不能为空");
        Assert.notBlank(password, "password不能为空");
        Assert.notBlank(jdbcUrl, "jdbcUrl不能为空");
        Assert.notBlank(driverClass, "driverClass不能为空");

        try (HikariDataSource dataSource = new HikariDataSource()) {
            DriverClassUtil.isDriverClassAvailable(driverClass);

            dataSource.setJdbcUrl(jdbcUrl);
            dataSource.setUsername(username);
            dataSource.setPassword(password);
            dataSource.setDriverClassName(driverClass);

            // 设置连接池配置（测试专用，最小化资源占用）
            dataSource.setPoolName("Test-HikariPool");
            dataSource.setMinimumIdle(1);
            dataSource.setMaximumPoolSize(2);

            // 设置连接超时（用于测试）
            int timeout = 10;
            dataSource.setConnectionTimeout(TimeUnit.SECONDS.toMillis(timeout));
            // 设置验证超时
            dataSource.setValidationTimeout(TimeUnit.SECONDS.toMillis(5));
            // 设置测试查询
            DbType dbType = JdbcUtils.getDbType(jdbcUrl);
            if (dbType == DbType.ORACLE) {
                dataSource.setConnectionTestQuery("SELECT 1 FROM DUAL");
            } else if (dbType == DbType.DB2) {
                dataSource.setConnectionTestQuery("select 1 from sysibm.sysdummy1");
            } else {
                dataSource.setConnectionTestQuery("SELECT 1");
            }
            // 测试完成后立即关闭空闲连接
            dataSource.setIdleTimeout(TimeUnit.SECONDS.toMillis(1));
            dataSource.setMaxLifetime(TimeUnit.SECONDS.toMillis(30));
            // 禁用泄漏检测（测试不需要）
            dataSource.setLeakDetectionThreshold(0);

            // 尝试获取连接以测试
            try (Connection connection = dataSource.getConnection()) {
                // 5秒超时验证连接
                return connection.isValid(5);
            }
        } catch (SQLException e) {
            log.error("测试数据源连接失败: {}", e.getMessage());
            throw new PlatformException("测试数据源连接失败" + e.getMessage());
        }
    }

    public Boolean removeDataSource(String dataSourceId) {
        try {
            // 检查数据源是否存在
            if (!dynamicRoutingDataSource.getDataSources().containsKey(dataSourceId)) {
                log.warn("数据源 {} 不存在，无需删除", dataSourceId);
                return false;
            }
            // 获取要删除的数据源
            DataSource dataSource = dynamicRoutingDataSource.getDataSource(dataSourceId);
            // 如果是HikariDataSource，检查是否有活跃连接
            if (dataSource instanceof HikariDataSource hikariDataSource) {
                HikariPoolMXBean hikariPoolMXBean = hikariDataSource.getHikariPoolMXBean();
                if (!ObjectUtils.isEmpty(hikariPoolMXBean)) {
                    int activeConnections = hikariPoolMXBean.getActiveConnections();
                    if (activeConnections > 0) {
                        log.warn("数据源 {} 仍有 {} 个活跃连接，建议等待连接释放后再删除", dataSourceId, activeConnections);
                        // 可以等待一段时间，等待活跃连接释放，最多等待5s
                        boolean connectionReleased = waitConnectionsRelease(hikariDataSource);
                        if (!connectionReleased) {
                            log.error("无法删除数据源 {}，仍有活跃连接未释放", dataSourceId);
                            return false;
                        }
                    }
                }
            }
            // 从动态数据源中移除
            dynamicRoutingDataSource.removeDataSource(dataSourceId);
            // 如果是HikariDataSource，需要手动关闭连接池
            if (dataSource instanceof HikariDataSource ds) {
                ds.close();
                log.debug("已关闭数据源 {} 的连接池", dataSourceId);
            }
            log.debug("成功删除数据源: {}", dataSourceId);
            return true;
        } catch (Exception e) {
            log.error("删除数据源 {} 失败: {}", dataSourceId, e.getMessage(), e);
            throw new PlatformException("删除数据源失败" + e.getMessage());
        }
    }

    private boolean waitConnectionsRelease(HikariDataSource hikariDataSource) {
        long startTime = System.currentTimeMillis();
        while (System.currentTimeMillis() - startTime < 5000) {
            try {
                int activeConnections = hikariDataSource.getHikariPoolMXBean().getActiveConnections();
                if (activeConnections == 0) {
                    log.debug("所有活跃连接已释放");
                    return true;
                }
                // 等待100毫秒再次检查
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("等待连接释放时被中断");
                return false;
            } catch (Exception e) {
                log.error("检查连接状态时出错: {}", e.getMessage());
                return false;
            }
        }
        // 超时后检查当前连接数
        try {
            int remainingConnections = hikariDataSource.getHikariPoolMXBean().getActiveConnections();
            log.warn("等待连接释放超时，仍有 {} 个活跃连接", remainingConnections);
        } catch (Exception e) {
            log.error("检查剩余连接数时出错: {}", e.getMessage());
        }
        return false;
    }

}
