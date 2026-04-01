package com.mysoft.platform.query.dao.impl;

import com.mysoft.platform.query.dao.api.BaseQueryDao;
import com.mysoft.platform.query.dao.mapper.BaseQueryMapper;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@AllArgsConstructor
public class BaseQueryDaoImpl implements BaseQueryDao {

    private final BaseQueryMapper baseQueryMapper;

    @Override
    public List<Map<String, Object>> executeQuery(String sql, Map<String, Object> params) {
        if (sql == null || sql.isBlank()) {
            throw new IllegalArgumentException("SQL语句不能为空");
        }
        return baseQueryMapper.executeQuery(sql, params);
    }

    @Override
    public Page<Map<String, Object>> executeQueryPage(String sql, Map<String, Object> params, Pageable pageable) {
        if (sql == null || sql.isBlank()) {
            throw new IllegalArgumentException("SQL语句不能为空");
        }
        if (pageable == null) {
            throw new IllegalArgumentException("Pageable不能为空");
        }

        // 简单count包装，复杂sql可能不兼容
        String countSql = "SELECT COUNT(*) as count FROM (" + sql + ") as temp";
        long total = executeCountQuery(countSql, params);
        if (total == 0) {
            return new PageImpl<>(Collections.emptyList(), pageable, 0);
        }

        // 执行分页查询
        String pageSql = sql + " LIMIT #{pageSize} OFFSET #{offset}";
        Map<String, Object> pageParams = params != null ? new HashMap<>(params) : new HashMap<>();
        pageParams.put("pageSize", pageable.getPageSize());
        pageParams.put("offset", pageable.getOffset());
        List<Map<String, Object>> content = baseQueryMapper.executeQuery(pageSql, pageParams);

        return new PageImpl<>(content, pageable, total);
    }

    private long executeCountQuery(String countSql, Map<String, Object> params) {
        List<Map<String, Object>> result = baseQueryMapper.executeQuery(countSql, params);
        if (result != null && !result.isEmpty()) {
            Map<String, Object> row = result.get(0);
            Object countValue = row.get("count");
            if (countValue != null) {
                if (countValue instanceof Number number) {
                    return number.longValue();
                } else {
                    return Long.parseLong(countValue.toString());
                }
            }
        }
        return 0L;
    }

}