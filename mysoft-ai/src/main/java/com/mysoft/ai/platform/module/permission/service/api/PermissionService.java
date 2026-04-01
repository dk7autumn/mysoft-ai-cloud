package com.mysoft.ai.platform.module.permission.service.api;


import com.mysoft.ai.platform.module.permission.domain.model.PermissionModel;
import com.mysoft.ai.platform.module.permission.domain.vo.PermissionVO;
import com.mysoft.platform.query.PageObject;

import java.util.List;

/**
 * PermissionService.
 *
 * @author wgq
 * @since 2026/1/28 14:04
 */
public interface PermissionService {
    Boolean save(PermissionVO vo);

    Boolean deleteById(Long id);

    PermissionModel getById(Long id);

    List<PermissionModel> getList(PermissionVO permissionVO);

    PageObject<PermissionModel> getPage(PermissionVO vo);
}
