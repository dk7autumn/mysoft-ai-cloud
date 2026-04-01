package com.mysoft.ai.web.module.chat.domain.convert;


import com.mysoft.ai.web.module.chat.dao.entity.ConversationFileEntity;
import com.mysoft.ai.web.module.chat.domain.model.chat.ConversationFileModel;
import com.mysoft.ai.web.module.chat.domain.vo.chat.ConversationFileVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * ConversationFileConvert.
 *
 * @author wgq
 * @since 2026/1/23 16:42
 */
@Mapper
public interface ConversationFileConvert {
    ConversationFileConvert INSTANCE = Mappers.getMapper(ConversationFileConvert.class);

    ConversationFileEntity toEntity(ConversationFileModel model);

    ConversationFileModel toModel(ConversationFileEntity entity);

    ConversationFileEntity toEntity(ConversationFileVO vo);

}
