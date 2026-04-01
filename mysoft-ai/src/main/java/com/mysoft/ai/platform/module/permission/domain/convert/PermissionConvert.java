package com.mysoft.ai.platform.module.permission.domain.convert;


import com.mysoft.ai.platform.module.permission.dao.entity.PermissionEntity;
import com.mysoft.ai.platform.module.permission.domain.model.PermissionModel;
import com.mysoft.ai.platform.module.permission.domain.vo.PermissionVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * PermissionConvert.
 *
 * @author wgq
 * @since 2026/1/28 12:09
 */
@Mapper
public interface PermissionConvert {
    PermissionConvert INSTANCE = Mappers.getMapper(PermissionConvert.class);

    PermissionEntity toEntity(PermissionModel model);

    PermissionModel toModel(PermissionEntity entity);

    PermissionEntity toEntity(PermissionVO vo);
}
