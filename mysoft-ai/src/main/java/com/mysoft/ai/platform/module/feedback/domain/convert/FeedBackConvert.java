package com.mysoft.ai.platform.module.feedback.domain.convert;


import com.mysoft.ai.platform.module.feedback.dao.entity.FeedBackEntity;
import com.mysoft.ai.platform.module.feedback.domain.model.FeedBackModel;
import com.mysoft.ai.platform.module.feedback.domain.vo.FeedBackVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * FeedBackConvert.
 *
 * @author wgq
 * @since 2026/1/28 12:09
 */
@Mapper
public interface FeedBackConvert {
    FeedBackConvert INSTANCE = Mappers.getMapper(FeedBackConvert.class);

    FeedBackEntity toEntity(FeedBackModel model);

    FeedBackModel toModel(FeedBackEntity entity);

    FeedBackEntity toEntity(FeedBackVO vo);
}
