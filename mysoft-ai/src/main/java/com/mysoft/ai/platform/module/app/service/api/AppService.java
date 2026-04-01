package com.mysoft.ai.platform.module.app.service.api;


import com.mysoft.ai.platform.module.app.domain.model.AppModel;
import com.mysoft.ai.platform.module.app.domain.vo.AppVO;
import com.mysoft.platform.query.PageObject;

import java.util.List;

/**
 * AppService.
 *
 * @author wgq
 * @since 2026/1/28 14:04
 */
public interface AppService {
    Boolean save(AppVO appVO);

    Boolean deleteById(Long id);

    AppModel getById(Long id);

    List<AppModel> getList();

    PageObject<AppModel> getPage(AppVO vo);
}
