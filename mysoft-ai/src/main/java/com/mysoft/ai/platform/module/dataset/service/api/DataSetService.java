package com.mysoft.ai.platform.module.dataset.service.api;

import com.alibaba.fastjson2.JSONObject;
import com.mysoft.ai.platform.module.dataset.domain.model.DataSetModel;
import com.mysoft.ai.platform.module.dataset.domain.vo.DataSetVO;
import com.mysoft.platform.query.PageObject;

import java.util.List;
import java.util.Map;

public interface DataSetService {

    PageObject<DataSetModel> getPage(DataSetVO vo);

    DataSetModel getInfoById(Long id);

    Boolean save(DataSetVO vo);

    Boolean delete(Long id);

    JSONObject executeQueryTest(Long dataSetId, Map<String, Object> params);

    List<Map<String, Object>> executeQuery(Long dataSetId, Map<String, Object> params);

    List<DataSetModel> getListAll();
}
