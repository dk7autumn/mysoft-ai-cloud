package com.mysoft.ai.platform.module.app.domain.convert;


import com.mysoft.ai.platform.module.app.dao.entity.AppEntity;
import com.mysoft.ai.platform.module.app.domain.model.AppModel;
import com.mysoft.ai.platform.module.app.domain.vo.AppVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * AppConvert.
 *
 * @author wgq
 * @since 2026/1/28 12:09
 */
@Mapper
public interface AppConvert {
    AppConvert INSTANCE = Mappers.getMapper(AppConvert.class);

    AppEntity toEntity(AppModel model);

    AppModel toModel(AppEntity entity);

    AppEntity toEntity(AppVO vo);
}
