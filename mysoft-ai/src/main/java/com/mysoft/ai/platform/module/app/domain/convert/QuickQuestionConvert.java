package com.mysoft.ai.platform.module.app.domain.convert;


import com.mysoft.ai.platform.module.app.dao.entity.QuickQuestionEntity;
import com.mysoft.ai.platform.module.app.domain.model.QuickQuestionModel;
import com.mysoft.ai.platform.module.app.domain.vo.QuickQuestionVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * QuickQuestionConvert.
 *
 * @author wgq
 * @since 2026/1/28 12:09
 */
@Mapper
public interface QuickQuestionConvert {
    QuickQuestionConvert INSTANCE = Mappers.getMapper(QuickQuestionConvert.class);

    QuickQuestionEntity toEntity(QuickQuestionModel model);

    QuickQuestionModel toModel(QuickQuestionEntity entity);

    QuickQuestionEntity toEntity(QuickQuestionVO vo);
}
