package com.mysoft.ai.platform.module.knowledge.domain.convert;


import com.mysoft.ai.platform.module.knowledge.dao.entity.KnowledgeInfoEntity;
import com.mysoft.ai.platform.module.knowledge.domain.model.KnowledgeInfoModel;
import com.mysoft.ai.platform.module.knowledge.domain.vo.KnowledgeInfoVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author wgq
 * @since 2026/3/18 16:30
 */
@Mapper
public interface KnowledgeInfoConvert {
    KnowledgeInfoConvert INSTANCE = Mappers.getMapper(KnowledgeInfoConvert.class);

    KnowledgeInfoEntity toEntity(KnowledgeInfoModel model);

    KnowledgeInfoModel toModel(KnowledgeInfoEntity entity);

    KnowledgeInfoEntity toEntity(KnowledgeInfoVO vo);
}
