package com.mysoft.ai.platform.module.dataset.controller;

import com.mysoft.ai.platform.base.PlatformBaseController;
import com.mysoft.ai.platform.module.dataset.domain.vo.DataSetVO;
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

@Tag(name = "Platform-数据集接口", description = "Platform-数据集接口")
@RestController
@RequestMapping(value = "/platform/dataset")
@MethodLog
public class DataSetController extends PlatformBaseController {

    @Operation(summary = "获取数据集分页列表", description = "获取数据集分页列表")
    @PostMapping(value = "/getDataSetPage")
    public Result<Object> getDataSetPage(@RequestBody DataSetVO vo) {
        PageObject<?> result = platformServiceFacade.getDataSetService().getPage(vo);
        return Result.ok(result);
    }

    @Operation(summary = "获取数据集信息", description = "获取数据集信息")
    @PostMapping(value = "/getDataSetInfo")
    public Result<Object> getDataSetInfo(@RequestBody Map<String, Object> params) {
        Long id = Optional.ofNullable(params.get("id"))
                .map(item -> Long.valueOf(item.toString()))
                .orElse(null);
        Object result = platformServiceFacade.getDataSetService().getInfoById(id);
        return Result.ok(result);
    }

    @Operation(summary = "保存数据集信息", description = "保存数据集信息")
    @PostMapping(value = "/saveDataSet")
    public Result<Object> saveDataSet(@RequestBody DataSetVO vo) {
        boolean isSuccess = platformServiceFacade.getDataSetService().save(vo);
        return Result.ok(isSuccess);
    }

    @Operation(summary = "删除数据集信息", description = "删除数据集信息")
    @PostMapping(value = "/deleteDataSet")
    public Result<Object> deleteDataSet(@RequestBody Map<String, Object> params) {
        Long id = Optional.ofNullable(params.get("id"))
                .map(item -> Long.valueOf(item.toString()))
                .orElse(null);
        boolean isSuccess = platformServiceFacade.getDataSetService().delete(id);
        return Result.ok(isSuccess);
    }

    @Operation(summary = "测试数据集信息", description = "测试数据集信息")
    @PostMapping(value = "/testDataSet")
    public Result<Object> testDataSet(@RequestBody DataSetVO vo) {
        Long datsetId = vo.getDataSetId();
        Map<String, Object> params = vo.getParams();
        Object result = platformServiceFacade.getDataSetService().executeQueryTest(datsetId, params);
        return Result.ok(result);
    }

}