package com.mysoft.ai.platform.module.datasource.domain.convert;

import com.mysoft.ai.platform.module.datasource.dao.entity.DataSourceEntity;
import com.mysoft.ai.platform.module.datasource.domain.model.DataSourceModel;
import com.mysoft.ai.platform.module.datasource.domain.vo.DataSourceVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface DataSourceConvert {

    DataSourceConvert INSTANCE = Mappers.getMapper(DataSourceConvert.class);

    DataSourceEntity toEntity(DataSourceModel model);

    DataSourceModel toModel(DataSourceEntity entity);

    DataSourceEntity toEntity(DataSourceVO vo);

}
