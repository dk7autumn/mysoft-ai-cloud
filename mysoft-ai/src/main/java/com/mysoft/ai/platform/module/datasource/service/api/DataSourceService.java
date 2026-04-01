package com.mysoft.ai.platform.module.datasource.service.api;


import com.mysoft.ai.platform.module.datasource.domain.model.DataSourceModel;
import com.mysoft.ai.platform.module.datasource.domain.vo.DataSourceVO;
import com.mysoft.platform.query.PageObject;

public interface DataSourceService {

    PageObject<DataSourceModel> getPage(DataSourceVO vo);

    DataSourceModel getInfoById(Long id);

    Boolean save(DataSourceVO vo);

    Boolean delete(Long id);

    Boolean test(DataSourceVO vo);

}
