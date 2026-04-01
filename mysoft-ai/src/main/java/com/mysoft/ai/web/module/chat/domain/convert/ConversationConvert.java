package com.mysoft.ai.web.module.chat.domain.convert;

import com.mysoft.ai.web.module.chat.dao.entity.ConversationEntity;
import com.mysoft.ai.web.module.chat.domain.model.chat.ConversationModel;
import com.mysoft.ai.web.module.chat.domain.vo.chat.ConversationCreateVO;
import com.mysoft.ai.web.module.chat.domain.vo.chat.ConversationVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * 会话转换类.
 *
 * @author wgq
 */
@Mapper
public interface ConversationConvert {

    ConversationConvert INSTANCE = Mappers.getMapper(ConversationConvert.class);

    ConversationEntity toEntity(ConversationModel model);

    ConversationModel toModel(ConversationEntity entity);

    ConversationEntity toEntity(ConversationVO vo);

    ConversationEntity toEntity(ConversationCreateVO vo);

}
