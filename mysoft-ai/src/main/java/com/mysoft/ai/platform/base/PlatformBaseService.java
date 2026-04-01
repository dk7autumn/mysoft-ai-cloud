package com.mysoft.ai.platform.base;

import com.mysoft.ai.platform.module.datasource.DynamicDataSourceManager;
import com.mysoft.ai.platform.module.datasource.service.api.DymaicQueryService;
import com.mysoft.ai.platform.module.oss.service.api.OssService;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;

@Getter
public abstract class PlatformBaseService {

    @Autowired
    private DynamicDataSourceManager dynamicDataSourceManager;

    @Autowired
    private DymaicQueryService dymaicQueryService;

    @Autowired
    private OssService ossService;


}
