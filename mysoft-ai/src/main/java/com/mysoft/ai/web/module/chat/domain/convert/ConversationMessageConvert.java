package com.mysoft.ai.web.module.chat.domain.convert;

import com.mysoft.ai.web.module.chat.dao.entity.ConversationMessageEntity;
import com.mysoft.ai.web.module.chat.domain.model.chat.ConversationMessageModel;
import com.mysoft.ai.web.module.chat.domain.vo.chat.ConversationMessageVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * 消息转换类.
 *
 * @author wgq
 */
@Mapper
public interface ConversationMessageConvert {

    ConversationMessageConvert INSTANCE = Mappers.getMapper(ConversationMessageConvert.class);

    ConversationMessageEntity toEntity(ConversationMessageModel model);

    ConversationMessageModel toModel(ConversationMessageEntity entity);

    ConversationMessageEntity toEntity(ConversationMessageVO vo);
    ConversationMessageVO toVo(ConversationMessageModel model);
}
