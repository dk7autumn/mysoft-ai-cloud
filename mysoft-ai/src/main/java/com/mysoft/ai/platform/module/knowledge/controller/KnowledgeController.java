package com.mysoft.ai.platform.module.knowledge.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mysoft.ai.platform.base.PlatformBaseController;
import com.mysoft.ai.platform.module.knowledge.dao.entity.KnowledgeInfoEntity;
import com.mysoft.ai.platform.module.knowledge.domain.vo.KnowledgeInfoVO;
import com.mysoft.ai.platform.module.knowledge.domain.vo.KnowledgeVO;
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
 * KnowledgeDao实现类.
 *
 * @author wgq
 * @since 2026/3/18 9:45
 */
@Tag(name = "Platform-知识库接口", description = "Platform-知识库接口")
@RestController
@RequestMapping(value = "/ai/knowledge")
@MethodLog
public class KnowledgeController extends PlatformBaseController {

    @Operation(summary = "获取知识库分页列表", description = "获取知识库分页列表")
    @PostMapping(value = "/getKnowledgePage")
    public Result<Object> getKnowledgePage(@RequestBody KnowledgeVO vo) {
        PageObject<?> result = platformServiceFacade.getKnowledgeService().getPage(vo);
        return Result.ok(result);
    }

    @Operation(summary = "获取知识库", description = "获取知识库")
    @PostMapping(value = "/getKnowledge")
    public Result<Object> getKnowledge(@RequestBody Map<String, Object> params) {
        Long id = Optional.ofNullable(params.get("id"))
                .map(item -> Long.valueOf(item.toString()))
                .orElse(null);
        Object result = platformServiceFacade.getKnowledgeService().getInfoById(id);
        return Result.ok(result);
    }

    @Operation(summary = "保存知识库", description = "保存知识库")
    @PostMapping(value = "/saveKnowledge")
    public Result<Object> saveKnowledge(@RequestBody KnowledgeVO vo) {
        boolean isSuccess = platformServiceFacade.getKnowledgeService().save(vo);
        return Result.ok(isSuccess);
    }

    @Operation(summary = "删除知识库", description = "删除知识库")
    @PostMapping(value = "/deleteKnowledge")
    public Result<Object> deleteKnowledge(@RequestBody Map<String, Object> params) {
        Long id = Optional.ofNullable(params.get("id"))
                .map(item -> Long.valueOf(item.toString()))
                .orElse(null);
        boolean isSuccess = platformServiceFacade.getKnowledgeService().delete(id);
        return Result.ok(isSuccess);
    }

    @Operation(summary = "获取知识库详情分页列表", description = "获取知识库详情分页列表")
    @PostMapping(value = "/getKnowledgeInfoPage")
    public Result<Object> getKnowledgeInfoPage(@RequestBody KnowledgeInfoVO vo) {
        Page<KnowledgeInfoEntity> result = platformServiceFacade.getKnowledgeInfoService().getPage2(vo);
        return Result.ok(result);
    }

    @Operation(summary = "保存知识库详情", description = "保存知识库详情")
    @PostMapping(value = "/saveKnowledgeInfo")
    public Result<Object> saveKnowledgeInfo(@RequestBody KnowledgeInfoVO vo) {
        boolean isSuccess = platformServiceFacade.getKnowledgeInfoService().save(vo);
        return Result.ok(isSuccess);
    }

    @Operation(summary = "获取知识库详情", description = "获取知识库详情")
    @PostMapping(value = "/getKnowledgeInfo")
    public Result<Object> getKnowledgeInfo(@RequestBody Map<String, Object> params) {
        Long id = Optional.ofNullable(params.get("id"))
                .map(item -> Long.valueOf(item.toString()))
                .orElse(null);
        Object result = platformServiceFacade.getKnowledgeInfoService().getInfoById(id);
        return Result.ok(result);
    }

    @Operation(summary = "删除知识库详情", description = "删除知识库详情")
    @PostMapping(value = "/deleteKnowledgeInfo")
    public Result<Object> deleteKnowledgeInfo(@RequestBody Map<String, Object> params) {
        Long id = Optional.ofNullable(params.get("id"))
                .map(item -> Long.valueOf(item.toString()))
                .orElse(null);
        boolean isSuccess = platformServiceFacade.getKnowledgeInfoService().delete(id);
        return Result.ok(isSuccess);
    }

//    @PostMapping("/file")
//    public Result<Object> parserFile(@RequestParam("file") MultipartFile file) {
//        try {
//            String s = FileParserUtil.parseFromStream(file.getInputStream(), file.getOriginalFilename());
//            return Result.ok(s);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//    }
}