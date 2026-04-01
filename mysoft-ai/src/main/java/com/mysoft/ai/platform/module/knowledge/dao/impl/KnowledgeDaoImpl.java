package com.mysoft.ai.platform.module.knowledge.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mysoft.ai.platform.module.knowledge.dao.api.KnowledgeDao;
import com.mysoft.ai.platform.module.knowledge.dao.entity.KnowledgeEntity;
import com.mysoft.ai.platform.module.knowledge.dao.mapper.KnowledgeMapper;
import com.mysoft.platform.query.dao.impl.BaseDaoImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

/**
 * KnowledgeDao实现类.
 *
 * @author wgq
 * @since 2026/3/18 9:45
 */
@Service
public class KnowledgeDaoImpl extends BaseDaoImpl<KnowledgeEntity> implements KnowledgeDao {

    private final KnowledgeMapper mapper;

    public KnowledgeDaoImpl(KnowledgeMapper mapper) {
        super(mapper);
        this.mapper = mapper;
    }

    @Override
    public Page<KnowledgeEntity> selectPage(String name, Pageable pageable) {
        QueryWrapper<KnowledgeEntity> wrapper = new QueryWrapper<>();
        wrapper.like(name != null && !name.isBlank(), "name", name);
        return selectPage(wrapper, pageable);
    }

}
