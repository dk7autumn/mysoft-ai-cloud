package com.mysoft.ai.platform.module.feedback.dao.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mysoft.ai.platform.module.feedback.dao.api.FeedBackDao;
import com.mysoft.ai.platform.module.feedback.dao.entity.FeedBackEntity;
import com.mysoft.ai.platform.module.feedback.dao.mapper.FeedBackMapper;
import com.mysoft.common.core.util.ObjectUtils;
import com.mysoft.common.token.UserContext;
import com.mysoft.platform.query.CustomQueryWrapper;
import com.mysoft.platform.query.dao.impl.BaseDaoImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

/**
 * FeedBackDaoImpl.
 *
 * @author wgq
 * @since 2026/1/28 12:04
 */
@Service
public class FeedBackDaoImpl extends BaseDaoImpl<FeedBackEntity> implements FeedBackDao {
    private final FeedBackMapper mapper;

    public FeedBackDaoImpl(FeedBackMapper mapper) {
        super(mapper);
        this.mapper = mapper;
    }

    @Override
    public Page<FeedBackEntity> selectPage(Integer status, Integer feedbackType, Integer rating, String vannaTenantId, Pageable pageable) {
        LambdaQueryWrapper<FeedBackEntity> wrapper = CustomQueryWrapper.tenantLambda();
        wrapper.eq(!ObjectUtils.isEmpty(status), FeedBackEntity::getStatus, status);
        wrapper.eq(!ObjectUtils.isEmpty(feedbackType), FeedBackEntity::getFeedbackType, feedbackType);
        wrapper.eq(!ObjectUtils.isEmpty(rating), FeedBackEntity::getRating, rating);
        wrapper.like(!ObjectUtils.isBlank(vannaTenantId), FeedBackEntity::getVannaTenantId, vannaTenantId);
        wrapper.eq(FeedBackEntity::getCreateUserId, UserContext.getUserId());
        return selectPage(wrapper, pageable);
    }
}
