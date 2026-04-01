package com.mysoft.ai.platform.module.app.controller;


import com.mysoft.ai.platform.base.PlatformBaseController;
import com.mysoft.ai.platform.module.app.domain.model.AppModel;
import com.mysoft.ai.platform.module.app.domain.vo.AppVO;
import com.mysoft.ai.platform.module.app.domain.vo.QuickQuestionVO;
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
 * 应用管理接口
 *
 * @author wgq
 * @since 2026/1/28 11:50
 */
@Tag(name = "Platform-应用管理接口", description = "Platform-应用管理接口")
@RestController
@RequestMapping(value = "/ai/app")
@MethodLog
public class AppController extends PlatformBaseController {

    @Operation(summary = "应用分页列表", description = "应用分页列表")
    @PostMapping(value = "/getAppPage")
    public Result<?> getAppPage(@RequestBody AppVO vo) {
        PageObject<?> page = this.getPlatformServiceFacade().getAppService().getPage(vo);
        return Result.ok(page);
    }

    @Operation(summary = "获取应用信息列表", description = "获取应用信息列表")
    @PostMapping(value = "/getUserAppList")
    public Result<?> getUserAppList() {
        List<AppModel> list = this.getPlatformServiceFacade().getAppService().getList();
        return Result.ok(list);
    }

    @Operation(summary = "获取应用信息", description = "获取应用信息")
    @PostMapping(value = "/getAppInfo")
    public Result<Object> getAppInfo(@RequestBody Map<String, Object> params) {
        Long id = Optional.ofNullable(params.get("id"))
                .map(item -> Long.valueOf(item.toString()))
                .orElse(null);
        Object result = this.getPlatformServiceFacade().getAppService().getById(id);
        return Result.ok(result);
    }

    @Operation(summary = "保存应用", description = "保存应用")
    @PostMapping(value = "/saveApp")
    public Result<?> saveApp(@RequestBody AppVO appVO) {
        Boolean isSuccess = this.getPlatformServiceFacade().getAppService().save(appVO);
        return Result.ok(isSuccess);
    }

    @Operation(summary = "删除应用", description = "删除应用")
    @PostMapping(value = "/deleteApp")
    public Result<Object> deleteApp(@RequestBody Map<String, Object> params) {
        Long id = Optional.ofNullable(params.get("id"))
                .map(item -> Long.valueOf(item.toString()))
                .orElse(null);
        boolean isSuccess = this.getPlatformServiceFacade().getAppService().deleteById(id);
        return Result.ok(isSuccess);
    }
    
}
