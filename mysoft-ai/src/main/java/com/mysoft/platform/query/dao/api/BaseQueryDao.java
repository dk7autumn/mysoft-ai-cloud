package com.mysoft.platform.query.dao.api;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

/**
 * mybatis通用sql查询接口
 *
 * @author ququ
 * @since 2024-01-15
 */
public interface BaseQueryDao {

    /**
     * @param sql    预编译sql语句，参数格式化#｛paramName}
     * @param params 参数
     * @return 查询结果
     */
    List<Map<String, Object>> executeQuery(String sql, Map<String, Object> params);

    /**
     * @param sql      预编译sql语句，参数格式化#｛paramName}
     * @param params   参数
     * @param pageable 分页参数
     * @return 分页查询结果
     */
    Page<Map<String, Object>> executeQueryPage(String sql, Map<String, Object> params, Pageable pageable);

}
