package com.mysoft.ai.platform.module.datasource;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.toolkit.JdbcUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 数据库驱动工具类
 *
 * @author ququ
 * @since 2026-01-11
 */
public class DriverClassUtil {

    private static final Map<DbType, String> DB_TYPE_TO_DRIVER = new HashMap<>();

    static {
        // 初始化数据库类型到驱动类的映射
        DB_TYPE_TO_DRIVER.put(DbType.MYSQL, "com.mysql.cj.jdbc.Driver");
        DB_TYPE_TO_DRIVER.put(DbType.MARIADB, "org.mariadb.jdbc.Driver");
        DB_TYPE_TO_DRIVER.put(DbType.POSTGRE_SQL, "org.postgresql.Driver");
        DB_TYPE_TO_DRIVER.put(DbType.ORACLE, "oracle.jdbc.OracleDriver");
        // mybatis-plus历史遗留问题，sqlserver2005即代表sqlserver
        DB_TYPE_TO_DRIVER.put(DbType.SQL_SERVER2005, "com.microsoft.sqlserver.jdbc.SQLServerDriver");
        DB_TYPE_TO_DRIVER.put(DbType.SQL_SERVER, "com.microsoft.sqlserver.jdbc.SQLServerDriver");
        DB_TYPE_TO_DRIVER.put(DbType.SQLITE, "org.sqlite.JDBC");
        DB_TYPE_TO_DRIVER.put(DbType.DB2, "com.ibm.db2.jcc.DB2Driver");
        DB_TYPE_TO_DRIVER.put(DbType.H2, "org.h2.Driver");
        DB_TYPE_TO_DRIVER.put(DbType.HSQL, "org.hsqldb.jdbc.JDBCDriver");
        DB_TYPE_TO_DRIVER.put(DbType.DM, "dm.jdbc.driver.DmDriver");
        DB_TYPE_TO_DRIVER.put(DbType.KINGBASE_ES, "com.kingbase8.Driver");
        DB_TYPE_TO_DRIVER.put(DbType.OSCAR, "com.oscar.Driver");
        DB_TYPE_TO_DRIVER.put(DbType.CLICK_HOUSE, "ru.yandex.clickhouse.ClickHouseDriver");
        DB_TYPE_TO_DRIVER.put(DbType.GAUSS, "com.huawei.gauss200.jdbc.Driver");
    }

    public static String getDriverClass(String jdbcUrl) {
        if (null == jdbcUrl || jdbcUrl.trim().isBlank()) {
            throw new IllegalArgumentException("jdbcUrl不能为空");
        }
        DbType dbType = JdbcUtils.getDbType(jdbcUrl);
        return getDriverClass(dbType);
    }

    public static String getDriverClass(DbType dbType) {
        if (dbType == null) {
            throw new IllegalArgumentException("dbType不能为空");
        }
        String driverClassName = DB_TYPE_TO_DRIVER.get(dbType);
        isDriverClassAvailable(driverClassName);
        return driverClassName;
    }

    public static void isDriverClassAvailable(String driverClass) {
        if (null == driverClass || driverClass.trim().isBlank()) {
            throw new IllegalArgumentException("driverClass不能为空");
        }
        try {
            Class.forName(driverClass);
        } catch (ClassNotFoundException e) {
            throw new IllegalArgumentException("数据库驱动不存在");
        }
    }

}
