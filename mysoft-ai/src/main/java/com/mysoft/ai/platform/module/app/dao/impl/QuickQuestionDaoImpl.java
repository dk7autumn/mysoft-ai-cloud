package com.mysoft.ai.platform.module.app.dao.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mysoft.ai.platform.module.app.dao.api.QuickQuestionDao;
import com.mysoft.ai.platform.module.app.dao.entity.QuickQuestionEntity;
import com.mysoft.ai.platform.module.app.dao.mapper.QuickQuestionMapper;
import com.mysoft.platform.query.dao.impl.BaseDaoImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * QuickQuestionDaoImpl.
 *
 * @author wgq
 * @since 2026/1/28 12:04
 */
@Service
public class QuickQuestionDaoImpl extends BaseDaoImpl<QuickQuestionEntity> implements QuickQuestionDao {
    private final QuickQuestionMapper mapper;

    public QuickQuestionDaoImpl(QuickQuestionMapper mapper) {
        super(mapper);
        this.mapper = mapper;
    }

    @Override
    public List<QuickQuestionEntity> selectAllByCode(String appCode) {
        LambdaQueryWrapper<QuickQuestionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QuickQuestionEntity::getAppCode, appCode);
        return mapper.selectList(wrapper);
    }

    @Override
    public Page<QuickQuestionEntity> selectPage(String appCode, Pageable pageable) {
        QueryWrapper<QuickQuestionEntity> wrapper = new QueryWrapper<>();
        wrapper.eq(appCode != null && !appCode.isBlank(), "app_code", appCode);
        return selectPage(wrapper, pageable);
    }

}
