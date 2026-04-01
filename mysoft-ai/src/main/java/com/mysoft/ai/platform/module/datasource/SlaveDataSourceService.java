package com.mysoft.ai.platform.module.datasource;


import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 从数据源 业务层.
 *
 * @author wgq
 * @since 2026/3/13 14:16
 */
@Slf4j
@Service
@AllArgsConstructor
public class SlaveDataSourceService {

    private final JdbcTemplate jdbcTemplate;

    @DS("slave")
    public List<Map<String, Object>> queryFromSqlServer(String sql) {
        return jdbcTemplate.queryForList(sql);
    }
}
