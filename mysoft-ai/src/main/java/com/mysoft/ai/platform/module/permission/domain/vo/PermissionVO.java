package com.mysoft.ai.platform.module.permission.domain.vo;


import com.mysoft.platform.web.PageVO;
import lombok.Getter;
import lombok.Setter;

/**
 * PermissionVO.
 *
 * @author wgq
 * @since 2026/1/28 14:01
 */
@Getter
@Setter
public class PermissionVO extends PageVO {

    private Long id;

    private String appCode;

    private String tableName;

    private String permission;

    private String remarks;

    private Integer status;
}
