package com.mysoft.ai.platform.module.dataset.domain.vo;

import com.mysoft.platform.web.PageVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class DataSetVO extends PageVO {

    private Long id;

    // 等同于id
    @Schema(title = "等同于id")
    private Long dataSetId;

    /**
     * 数据源id
     */
    @Schema(title = "数据源id")
    private Long dataSourceId;

    /**
     * 名称
     */
    @Schema(title = "名称")
    private String name;

    /**
     * 查询sql
     */
    @Schema(title = "查询sql")
    private String querySql;

    /**
     * 备注
     */
    @Schema(title = "备注")
    private String remarks;

    /**
     * 参数
     */
    @Schema(title = "参数")
    Map<String, Object> params;

}
