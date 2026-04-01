package com.mysoft.ai.platform.module.attachment.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mysoft.ai.platform.module.attachment.dao.api.BizAttachmentDao;
import com.mysoft.ai.platform.module.attachment.dao.entity.BizAttachmentEntity;
import com.mysoft.ai.platform.module.attachment.dao.mapper.BizAttachmentMapper;
import com.mysoft.platform.query.dao.impl.BaseDaoImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BizAttachmentDaoImpl extends BaseDaoImpl<BizAttachmentEntity> implements BizAttachmentDao {

    private final BizAttachmentMapper mapper;

    public BizAttachmentDaoImpl(BizAttachmentMapper mapper) {
        super(mapper);
        this.mapper = mapper;
    }

    @Override
    public Page<BizAttachmentEntity> selectPage(String name, Pageable pageable) {
        QueryWrapper<BizAttachmentEntity> wrapper = new QueryWrapper<>();
        wrapper.like(name != null && !name.isBlank(), "name", name);
        return selectPage(wrapper, pageable);
    }

    @Override
    public BizAttachmentEntity selectByFileId(String fileId) {
        QueryWrapper<BizAttachmentEntity> wrapper = new QueryWrapper<>();
        wrapper.eq("file_id", fileId);
        return mapper.selectOne(wrapper);
    }

    @Override
    public List<BizAttachmentEntity> selectByFileIds(List<String> fileIdList) {
        QueryWrapper<BizAttachmentEntity> wrapper = new QueryWrapper<>();
        wrapper.in("file_id", fileIdList);
        return mapper.selectList(wrapper);
    }

    @Override
    public List<BizAttachmentEntity> selectByBizObjectId(Long bizObjectId) {
        QueryWrapper<BizAttachmentEntity> wrapper = new QueryWrapper<>();
        wrapper.eq("biz_object_id", bizObjectId);
        return mapper.selectList(wrapper);
    }

}
