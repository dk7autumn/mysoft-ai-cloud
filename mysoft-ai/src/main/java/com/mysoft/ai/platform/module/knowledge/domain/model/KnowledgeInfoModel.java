package com.mysoft.ai.platform.module.knowledge.domain.model;


import com.mysoft.ai.common.domain.model.BaseModel;
import com.mysoft.ai.platform.module.qdrant.vo.VectorSearchResult;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * KnowledgeInfoModel.
 *
 * @author wgq
 * @since 2026/3/18 16:27
 */
@Getter
@Setter
public class KnowledgeInfoModel extends BaseModel {

    private Long knowledgeId;

    private String fileId;

    private String fileName;

    private Integer chunkCount;

    private Integer status;

    private List<VectorSearchResult> vectorResult;
}
