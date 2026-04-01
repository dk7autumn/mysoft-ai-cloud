package com.mysoft.ai.platform.module.knowledge.domain.vo;


import com.mysoft.platform.web.PageVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * KnowledgeInfoVO.
 *
 * @author wgq
 * @since 2026/3/18 16:26
 */
@Getter
@Setter
public class KnowledgeInfoVO extends PageVO {
    private Long id;

    @Schema(title = "knowledgeId")
    private Long knowledgeId;

    @Schema(title = "fileId")
    private String fileId;

    @Schema(title = "fileName")
    private String fileName;

    @Schema(title = "数据量")
    private Integer chunkCount;

    @Schema(title = "状态(0:关闭;1:开启)")
    private Integer status;
}
