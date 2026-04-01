package com.mysoft.ai.platform.module.datasource.service.api;


import java.util.List;
import java.util.Map;

public interface DymaicQueryService {

    List<Map<String, Object>> dynamicQuery(Long dataSourceId, String sql, Map<String, Object> params);

}
