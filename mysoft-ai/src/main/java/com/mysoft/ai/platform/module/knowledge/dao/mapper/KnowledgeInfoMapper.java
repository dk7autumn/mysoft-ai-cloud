package com.mysoft.ai.platform.module.knowledge.dao.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mysoft.ai.platform.module.knowledge.dao.entity.KnowledgeInfoEntity;
import org.apache.ibatis.annotations.Param;

/**
 * KnowledgeInfoMapper.
 *
 * @author wgq
 * @since 2026/3/18 15:54
 */
public interface KnowledgeInfoMapper extends BaseMapper<KnowledgeInfoEntity> {

    Page<KnowledgeInfoEntity> selectPage(@Param("fileName") String fileName, @Param("status") Integer status,
                                         Page<KnowledgeInfoEntity> page);
}
