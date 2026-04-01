package com.mysoft.ai.platform.module.datasource.service.impl;

import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import com.mysoft.ai.platform.module.datasource.service.api.DymaicQueryService;
import com.mysoft.common.core.assist.Assert;
import com.mysoft.platform.exception.PlatformException;
import com.mysoft.platform.query.dao.mapper.BaseQueryMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@AllArgsConstructor
@Slf4j
public class DymaicQueryServiceImpl implements DymaicQueryService {

    private final BaseQueryMapper baseQueryMapper;

    @Override
    public List<Map<String, Object>> dynamicQuery(Long dataSourceId, String sql, Map<String, Object> params) {
        try {
            Assert.notNull(dataSourceId, "dataSourceId不能为空");
            //切换数据源
            DynamicDataSourceContextHolder.push(dataSourceId.toString());
            //执行自定义sql
            return baseQueryMapper.executeQuery(sql, params);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException("sql执行失败：" + e.getMessage());
        } finally {
            //切回主数据源
            DynamicDataSourceContextHolder.poll();
        }
    }

}