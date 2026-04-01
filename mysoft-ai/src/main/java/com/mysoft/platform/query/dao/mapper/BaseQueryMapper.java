package com.mysoft.platform.query.dao.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;
import java.util.Map;

/**
 * mybatis 通用查询 mapper，用于直接执行原生sql的情况，常见于执行动态拼接查询sql
 *
 * @author ququ
 * @since 2025-11-04
 */
@Mapper
public interface BaseQueryMapper {

    @SelectProvider(type = SelectSqlProvider.class, method = "executeQuery")
    List<Map<String, Object>> executeQuery(@org.apache.ibatis.annotations.Param("sql") String sql,
                                           @org.apache.ibatis.annotations.Param("params") Map<String, Object> params);


}
