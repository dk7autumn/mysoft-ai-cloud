package com.mysoft.ai.platform.module.knowledge.domain.vo;

import com.mysoft.platform.web.PageVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * KnowledgeVO.
 *
 * @author wgq
 * @since 2026/3/18 9:45
 */
@Getter
@Setter
public class KnowledgeVO extends PageVO {

    private Long id;

    /**
     * 名称
     */
    @Schema(title = "名称")
    private String name;

    /**
     * 用户id.
     */
    @Schema(title = "用户id")
    private String userId;

    /**
     * 类型
     */
    @Schema(title = "类型(1:通用)")
    private Integer type;

    /**
     * 描述
     */
    private String description;

}
