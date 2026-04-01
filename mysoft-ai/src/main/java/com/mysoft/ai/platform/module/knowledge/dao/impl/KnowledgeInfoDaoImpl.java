package com.mysoft.ai.platform.module.knowledge.dao.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mysoft.ai.platform.module.knowledge.dao.api.KnowledgeInfoDao;
import com.mysoft.ai.platform.module.knowledge.dao.entity.KnowledgeInfoEntity;
import com.mysoft.ai.platform.module.knowledge.dao.mapper.KnowledgeInfoMapper;
import com.mysoft.common.core.util.ObjectUtils;
import com.mysoft.platform.query.dao.impl.BaseDaoImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

/**
 * @author wgq
 * @since 2026/3/18 15:55
 */
@Service
public class KnowledgeInfoDaoImpl extends BaseDaoImpl<KnowledgeInfoEntity> implements KnowledgeInfoDao {
    private final KnowledgeInfoMapper mapper;

    public KnowledgeInfoDaoImpl(KnowledgeInfoMapper mapper) {
        super(mapper);
        this.mapper = mapper;
    }

    @Override
    public KnowledgeInfoEntity selectByFileId(String fileId) {
        LambdaQueryWrapper<KnowledgeInfoEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KnowledgeInfoEntity::getFileId, fileId);
        return mapper.selectOne(wrapper);
    }

    @Override
    public Page<KnowledgeInfoEntity> selectPage(String fileName, Integer status, Pageable pageable) {
        LambdaQueryWrapper<KnowledgeInfoEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(!ObjectUtils.isBlank(fileName), KnowledgeInfoEntity::getFileName, fileName);
        wrapper.eq(!ObjectUtils.isEmpty(status), KnowledgeInfoEntity::getStatus, status);
        return selectPage(wrapper, pageable);
    }

    @Override
    public com.baomidou.mybatisplus.extension.plugins.pagination.Page<KnowledgeInfoEntity> selectPage2(String fileName, Integer status, com.baomidou.mybatisplus.extension.plugins.pagination.Page<KnowledgeInfoEntity> page) {
        return mapper.selectPage(fileName, status, page);
    }
}
