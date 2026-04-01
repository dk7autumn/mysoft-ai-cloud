package com.mysoft.ai.platform.module.app.controller;


import com.mysoft.ai.platform.base.PlatformBaseController;
import com.mysoft.ai.platform.module.app.domain.model.QuickQuestionModel;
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
 * 快捷提问 controller
 *
 * @author wgq
 * @since 2026/1/28 11:50
 */
@Tag(name = "Platform-应用快捷提问问题接口", description = "Platform-应用快捷提问问题接口")
@RestController
@RequestMapping(value = "/ai/app")
@MethodLog
public class QuickQuestionController extends PlatformBaseController {

    @Operation(summary = "获取快捷提问分页列表", description = "获取快捷提问分页列表")
    @PostMapping(value = "/getQuickQuestionPage")
    public Result<?> getQuickQuestionPage(@RequestBody QuickQuestionVO quickQuestionVO) {
        PageObject<?> page = this.getPlatformServiceFacade().getQuickQuestionService().getPage(quickQuestionVO);
        return Result.ok(page);
    }

    @Operation(summary = "获取快捷提问列表", description = "获取快捷提问列表")
    @PostMapping(value = "/getQuickQuestionList")
    public Result<?> getQuickQuestionList(@RequestBody Map<String, Object> params) {
        String appCode = Optional.ofNullable(params.get("appCode"))
                .map(Object::toString)
                .orElse(null);
        List<QuickQuestionModel> list = this.getPlatformServiceFacade().getQuickQuestionService().getListByCode(appCode);
        return Result.ok(list);
    }

    @Operation(summary = "获取快捷提问信息", description = "获取快捷提问信息")
    @PostMapping(value = "/getQuickQuestionInfo")
    public Result<Object> getQuickQuestionInfo(@RequestBody Map<String, Object> params) {
        Long id = Optional.ofNullable(params.get("id"))
                .map(item -> Long.valueOf(item.toString()))
                .orElse(null);
        Object result = this.getPlatformServiceFacade().getQuickQuestionService().getById(id);
        return Result.ok(result);
    }

    @Operation(summary = "保存快捷提问", description = "保存快捷提问")
    @PostMapping(value = "/saveQuickQuestion")
    public Result<?> saveQuickQuestion(@RequestBody QuickQuestionVO appVO) {
        Boolean isSuccess = this.getPlatformServiceFacade().getQuickQuestionService().save(appVO);
        return Result.ok(isSuccess);
    }

    @Operation(summary = "删除快捷提问", description = "删除快捷提问")
    @PostMapping(value = "/deleteQuickQuestion")
    public Result<Object> deleteQuickQuestion(@RequestBody Map<String, Object> params) {
        Long id = Optional.ofNullable(params.get("id"))
                .map(item -> Long.valueOf(item.toString()))
                .orElse(null);
        boolean isSuccess = this.getPlatformServiceFacade().getQuickQuestionService().deleteById(id);
        return Result.ok(isSuccess);
    }
}
