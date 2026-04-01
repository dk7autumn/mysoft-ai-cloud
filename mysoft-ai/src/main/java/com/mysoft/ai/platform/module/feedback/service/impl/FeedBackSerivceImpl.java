package com.mysoft.ai.platform.module.feedback.service.impl;


import com.mysoft.ai.common.domain.vanna.Vanna2Response;
import com.mysoft.ai.common.domain.vanna.VannaFeedbackRequest;
import com.mysoft.ai.platform.module.feedback.dao.api.FeedBackDao;
import com.mysoft.ai.platform.module.feedback.dao.entity.FeedBackEntity;
import com.mysoft.ai.platform.module.feedback.domain.convert.FeedBackConvert;
import com.mysoft.ai.platform.module.feedback.domain.model.FeedBackModel;
import com.mysoft.ai.platform.module.feedback.domain.vo.FeedBackVO;
import com.mysoft.ai.platform.module.feedback.service.api.FeedBackService;
import com.mysoft.ai.platform.module.vanna.service.Vanna2Service;
import com.mysoft.common.core.assist.Assert;
import com.mysoft.common.core.util.ObjectUtils;
import com.mysoft.common.token.UserContext;
import com.mysoft.platform.exception.PlatformException;
import com.mysoft.platform.exception.WebApiException;
import com.mysoft.platform.query.PageObject;
import com.mysoft.platform.query.dao.entity.BaseAuditEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * FeedBackSerivceImpl.
 *
 * @author wgq
 * @since 2026/1/28 14:05
 */
@Slf4j
@Service
public class FeedBackSerivceImpl implements FeedBackService {

    @Autowired
    private FeedBackDao feedBackDao;

    @Lazy
    @Autowired
    private Vanna2Service vanna2Service;

    @Override
    public Boolean save(FeedBackVO vo) {
        try {
            String question = vo.getQuestion();
            String generatedSql = vo.getGeneratedSql();

            Assert.notBlank(question, "question不能为空");
            Assert.notBlank(generatedSql, "generatedSql不能为空");

            Integer feedbackType = vo.getFeedbackType();
            String correctSql = vo.getCorrectSql();
            Integer rating = vo.getRating();
            if (!ObjectUtils.isEmpty(rating)) {
                if (rating < 1 || rating > 5) {
                    throw new WebApiException("星级只能是1-5星");
                }
            }
            if (!ObjectUtils.isEmpty(feedbackType)) {
                if (!List.of(0, 1)
                        .contains(feedbackType)) {
                    throw new WebApiException("反馈类型只能为0:dislike或者1:like");
                }
                if (feedbackType == 0) {
                    Assert.notBlank(correctSql, "反馈点踩,correctSql不能为空");
                }
            }

            FeedBackEntity entity = FeedBackConvert.INSTANCE.toEntity(vo);

            Long id = entity.getId();
            if (null != id) {
                FeedBackEntity oldEntity = feedBackDao.selectById(id);
                if (null != oldEntity) {
                    BaseAuditEntity.setEntityProperty(entity, oldEntity);
                }
                //提交反馈给vanna
                VannaFeedbackRequest request = new VannaFeedbackRequest();
                request.setQuestion(question);
                request.setGenerated_sql(generatedSql);
                request.setFeedback_type(feedbackType == 0 ? "dislike" : "like");
                request.setRating(rating);
                request.setCorrect_sql(correctSql);
                boolean result = vanna2Service.qualityFeedback(request);
                if (result) {
                    entity.setStatus(1);
                }
            }
            feedBackDao.save(entity);
            return true;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new WebApiException(e.getMessage());
        }
    }

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Override
    public void saveFeedbackRecord(Vanna2Response response, String originalQuestion, String userId) {
        try {
            UserContext.setUserId(userId);
            UserContext.setTenantId("");
            FeedBackEntity entity = new FeedBackEntity();
            if (response != null) {
                entity.setQuestion(response.getQuestion());
                entity.setGeneratedSql(response.getSql());
                entity.setRequestId(response.getRequest_id());
                entity.setVannaTenantId(response.getTenant_id());
                entity.setContextCount(response.getContext_count());
                entity.setPrompt(response.getPrompt());
            } else {
                entity.setQuestion(originalQuestion);
            }
            feedBackDao.save(entity);
            log.info("保存原始问题和sql记录到反馈表成功");

        } catch (Exception e) {
            log.error("保存反馈记录失败", e);
        }
    }

    @Override
    public Boolean deleteById(Long id) {
        try {
            Assert.notNull(id, "id is null");
            FeedBackEntity app = feedBackDao.selectById(id);
            if (null != app) {
                feedBackDao.deleteById(app.getId());
            }
            return true;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new WebApiException(e.getMessage());
        }
    }

    @Override
    public FeedBackModel getById(Long id) {
        try {
            Assert.notNull(id, "id is null");
            FeedBackEntity app = feedBackDao.selectById(id);
            return FeedBackConvert.INSTANCE.toModel(app);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new WebApiException(e.getMessage());
        }
    }

    @Override
    public PageObject<FeedBackModel> getPage(FeedBackVO vo) {
        try {
            Page<FeedBackEntity> pageResult = feedBackDao.selectPage(vo.getStatus(), vo.getFeedbackType()
                    , vo.getRating(), vo.getVannaTenantId(), vo.getPage());

            List<FeedBackEntity> content = pageResult.getContent();
            List<FeedBackModel> result = content.stream()
                    .map(FeedBackConvert.INSTANCE::toModel)
                    .collect(Collectors.toList());

            return PageObject.<FeedBackModel>source(pageResult)
                    .setData(result);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new PlatformException(e.getMessage());
        }
    }
}
