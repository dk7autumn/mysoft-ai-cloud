package com.mysoft.ai.platform.module.datasource.controller;

import com.mysoft.ai.platform.base.PlatformBaseController;
import com.mysoft.ai.platform.module.datasource.domain.vo.DataSourceVO;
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

@Tag(name = "Platform-数据源接口", description = "Platform-数据源接口")
@RestController
@RequestMapping(value = "/platform/datasource")
@MethodLog
public class DataSourceController extends PlatformBaseController {

    @Operation(summary = "获取数据源分页列表", description = "获取数据源分页列表")
    @PostMapping(value = "/getDataSourcePage")
    public Result<Object> getDataSourcePage(@RequestBody DataSourceVO vo) {
        PageObject<?> result = platformServiceFacade.getDataSourceService().getPage(vo);
        return Result.ok(result);
    }

    @Operation(summary = "获取数据源信息", description = "获取数据源信息")
    @PostMapping(value = "/getDataSourceInfo")
    public Result<Object> getDataSourceInfo(@RequestBody Map<String, Object> params) {
        Long id = Optional.ofNullable(params.get("id"))
                .map(item -> Long.valueOf(item.toString()))
                .orElse(null);
        Object result = platformServiceFacade.getDataSourceService().getInfoById(id);
        return Result.ok(result);
    }

    @Operation(summary = "保存数据源信息", description = "保存数据源信息")
    @PostMapping(value = "/saveDataSource")
    public Result<Object> saveDataSource(@RequestBody DataSourceVO vo) {
        boolean isSuccess = platformServiceFacade.getDataSourceService().save(vo);
        return Result.ok(isSuccess);
    }

    @Operation(summary = "删除数据源信息", description = "删除数据源信息")
    @PostMapping(value = "/deleteDataSource")
    public Result<Object> deleteDataSource(@RequestBody Map<String, Object> params) {
        Long id = Optional.ofNullable(params.get("id"))
                .map(item -> Long.valueOf(item.toString()))
                .orElse(null);
        boolean isSuccess = platformServiceFacade.getDataSourceService().delete(id);
        return Result.ok(isSuccess);
    }

    @Operation(summary = "测试数据源信息", description = "测试数据源信息")
    @PostMapping(value = "/testDataSource")
    public Result<Object> testDataSource(@RequestBody DataSourceVO vo) {
        boolean isSuccess = platformServiceFacade.getDataSourceService().test(vo);
        return Result.ok(isSuccess);
    }

}