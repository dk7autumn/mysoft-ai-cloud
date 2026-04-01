package com.mysoft.ai.platform.module.feedback.service.api;


import com.mysoft.ai.common.domain.vanna.Vanna2Response;
import com.mysoft.ai.platform.module.feedback.domain.model.FeedBackModel;
import com.mysoft.ai.platform.module.feedback.domain.vo.FeedBackVO;
import com.mysoft.platform.query.PageObject;

/**
 * FeedBackService.
 *
 * @author wgq
 * @since 2026/1/28 14:04
 */
public interface FeedBackService {
    Boolean save(FeedBackVO vo);

    void saveFeedbackRecord(Vanna2Response response, String originalQuestion, String userId);

    Boolean deleteById(Long id);

    FeedBackModel getById(Long id);

    PageObject<FeedBackModel> getPage(FeedBackVO vo);
}
