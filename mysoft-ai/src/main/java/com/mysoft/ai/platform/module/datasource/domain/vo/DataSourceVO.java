package com.mysoft.ai.platform.module.datasource.domain.vo;

import com.mysoft.platform.web.PageVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DataSourceVO extends PageVO {

    private Long id;

    /**
     * 名称
     */
    @Schema(title = "名称")
    private String name;

    /**
     * 类型
     */
    @Schema(title = "类型")
     private String type;

    /**
     * 驱动类
     */
    @Schema(title = "驱动类")
    private String driverClass;

    /**
     * 连接地址
     */
    @Schema(title = "连接地址")
    private String url;

    /**
     * 用户名
     */
    @Schema(title = "用户名")
    private String username;

    /**
     * 密码
     */
    @Schema(title = "密码")
    private String password;

    /**
     * 备注
     */
    @Schema(title = "备注")
    private String remarks;

}
