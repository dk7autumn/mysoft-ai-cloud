package com.mysoft.ai.platform.module.app.service.api;


import com.mysoft.ai.platform.module.app.domain.model.QuickQuestionModel;
import com.mysoft.ai.platform.module.app.domain.vo.QuickQuestionVO;
import com.mysoft.platform.query.PageObject;

import java.util.List;

/**
 * QuickQuestionService.
 *
 * @author wgq
 * @since 2026/1/28 14:04
 */
public interface QuickQuestionService {
    Boolean save(QuickQuestionVO quickQuestionVO);

    Boolean deleteById(Long id);

    QuickQuestionModel getById(Long id);

    List<QuickQuestionModel> getListByCode(String appCode);

    PageObject<QuickQuestionModel> getPage(QuickQuestionVO vo);
}
