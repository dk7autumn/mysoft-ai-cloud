package com.mysoft.ai.platform.module.app.domain.vo;


import com.mysoft.platform.web.PageVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * AppVO.
 *
 * @author wgq
 * @since 2026/1/28 14:01
 */
@Getter
@Setter
public class AppVO extends PageVO {

    private Long id;

    @Schema(title = "应用名称")
    private String name;

    @Schema(title = "应用编码")
    private String code;

    @Schema(title = "排序")
    private Integer sortKey;

    @Schema(title = "应用图标")
    private String icon;

    @Schema(title = "备注")
    private String remarks;
}
