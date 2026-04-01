package com.mysoft.ai.platform.module.dataset.domain.convert;

import com.mysoft.ai.platform.module.dataset.dao.entity.DataSetEntity;
import com.mysoft.ai.platform.module.dataset.domain.model.DataSetModel;
import com.mysoft.ai.platform.module.dataset.domain.vo.DataSetVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface DataSetConvert {

    DataSetConvert INSTANCE = Mappers.getMapper(DataSetConvert.class);

    DataSetEntity toEntity(DataSetModel model);

    DataSetModel toModel(DataSetEntity entity);

    DataSetEntity toEntity(DataSetVO vo);

}
