package com.mysoft.ai.platform.module.knowledge.domain.convert;


import com.mysoft.ai.platform.module.knowledge.dao.entity.KnowledgeEntity;
import com.mysoft.ai.platform.module.knowledge.domain.model.KnowledgeModel;
import com.mysoft.ai.platform.module.knowledge.domain.vo.KnowledgeVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * KnowledgeConvert.
 *
 * @author wgq
 * @since 2026/3/18 9:45
 */
@Mapper
public interface KnowledgeConvert {

    KnowledgeConvert INSTANCE = Mappers.getMapper(KnowledgeConvert.class);

    KnowledgeEntity toEntity(KnowledgeModel model);

    KnowledgeModel toModel(KnowledgeEntity entity);

    KnowledgeEntity toEntity(KnowledgeVO vo);

}
