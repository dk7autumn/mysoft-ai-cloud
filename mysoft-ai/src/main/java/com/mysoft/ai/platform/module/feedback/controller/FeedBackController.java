package com.mysoft.ai.platform.module.feedback.controller;


import com.mysoft.ai.platform.base.PlatformBaseController;
import com.mysoft.ai.platform.module.feedback.domain.model.FeedBackModel;
import com.mysoft.ai.platform.module.feedback.domain.vo.FeedBackVO;
import com.mysoft.common.log.annotation.MethodLog;
import com.mysoft.platform.query.PageObject;
import com.mysoft.platform.web.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Optional;

/**
 * 反馈控制器.
 *
 * @author wgq
 * @since 2026/1/28 11:50
 */
@Tag(name = "Platform-反馈管理接口", description = "Platform-反馈管理接口")
@RestController
@RequestMapping(value = "/ai/feedback")
@MethodLog
public class FeedBackController extends PlatformBaseController {

    @Operation(summary = "反馈分页列表", description = "反馈分页列表")
    @PostMapping(value = "/getPage")
    public Result<?> getPage(@RequestBody FeedBackVO vo) {
        PageObject<FeedBackModel> page = this.getPlatformServiceFacade().getFeedBackService().getPage(vo);
        return Result.ok(page);
    }


    @Operation(summary = "获取反馈信息", description = "获取反馈信息")
    @PostMapping(value = "/getById")
    public Result<Object> getById(@RequestBody Map<String, Object> params) {
        Long id = Optional.ofNullable(params.get("id")).map(item -> Long.valueOf(item.toString())).orElse(null);
        Object result = this.getPlatformServiceFacade().getFeedBackService().getById(id);
        return Result.ok(result);
    }

    @Operation(summary = "保存反馈", description = "保存反馈")
    @PostMapping(value = "/save")
    public Result<?> save(@RequestBody FeedBackVO appVO) {
        Boolean isSuccess = this.getPlatformServiceFacade().getFeedBackService().save(appVO);
        return Result.ok(isSuccess);
    }

    @Operation(summary = "删除反馈", description = "删除反馈")
    @PostMapping(value = "/delete")
    public Result<Object> delete(@RequestBody Map<String, Object> params) {
        Long id = Optional.ofNullable(params.get("id")).map(item -> Long.valueOf(item.toString())).orElse(null);
        boolean isSuccess = this.getPlatformServiceFacade().getFeedBackService().deleteById(id);
        return Result.ok(isSuccess);
    }
}
