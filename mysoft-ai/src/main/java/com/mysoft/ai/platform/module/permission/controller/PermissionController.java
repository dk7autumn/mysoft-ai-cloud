package com.mysoft.ai.platform.module.permission.controller;


import com.mysoft.ai.platform.base.PlatformBaseController;
import com.mysoft.ai.platform.module.permission.domain.model.PermissionModel;
import com.mysoft.ai.platform.module.permission.domain.vo.PermissionVO;
import com.mysoft.common.log.annotation.MethodLog;
import com.mysoft.platform.query.PageObject;
import com.mysoft.platform.web.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 权限管理控制器.
 *
 * @author wgq
 * @since 2026/1/28 11:50
 */
@Tag(name = "Platform-权限管理接口", description = "Platform-权限管理接口")
@RestController
@RequestMapping(value = "/ai/permission")
@MethodLog
public class PermissionController extends PlatformBaseController {

    @Operation(summary = "获取权限管理分页列表", description = "获取权限管理分页列表")
    @PostMapping(value = "/getPage")
    public Result<?> getPage(@RequestBody PermissionVO permissionVO) {
        PageObject<PermissionModel> page = this.getPlatformServiceFacade().getPermissionService().getPage(permissionVO);
        return Result.ok(page);
    }

    @Operation(summary = "获取权限管理列表", description = "获取权限管理列表")
    @PostMapping(value = "/getList")
    public Result<?> getList(@RequestBody PermissionVO permissionVO) {
        List<PermissionModel> list = this.getPlatformServiceFacade().getPermissionService().getList(permissionVO);
        return Result.ok(list);
    }

    @Operation(summary = "获取权限信息", description = "获取权限信息")
    @PostMapping(value = "/getById")
    public Result<Object> getById(@RequestBody Map<String, Object> params) {
        Long id = Optional.ofNullable(params.get("id"))
                .map(item -> Long.valueOf(item.toString()))
                .orElse(null);
        Object result = this.getPlatformServiceFacade().getPermissionService().getById(id);
        return Result.ok(result);
    }

    @Operation(summary = "保存权限", description = "保存权限")
    @PostMapping(value = "/save")
    public Result<?> save(@RequestBody PermissionVO appVO) {
        Boolean isSuccess = this.getPlatformServiceFacade().getPermissionService().save(appVO);
        return Result.ok(isSuccess);
    }

    @Operation(summary = "删除权限", description = "删除权限")
    @PostMapping(value = "/delete")
    public Result<Object> delete(@RequestBody Map<String, Object> params) {
        Long id = Optional.ofNullable(params.get("id"))
                .map(item -> Long.valueOf(item.toString()))
                .orElse(null);
        boolean isSuccess = this.getPlatformServiceFacade().getPermissionService().deleteById(id);
        return Result.ok(isSuccess);
    }
}
