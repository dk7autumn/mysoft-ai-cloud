package com.mysoft.platform.query.dao.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mysoft.platform.query.BatchSaveComparator;
import com.mysoft.platform.query.dao.api.BaseDao;
import com.mysoft.platform.query.dao.entity.IdEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

public class BaseDaoImpl<E extends IdEntity> implements BaseDao<E> {

    private final BaseMapper<E> mapper;

    public BaseDaoImpl(BaseMapper<E> mapper) {
        this.mapper = mapper;
    }

    @Override
    public org.springframework.data.domain.Page<E> selectPage(Wrapper<E> wrapper,
                                                              org.springframework.data.domain.Pageable pageable) {
        Page<E> page = new Page<>(pageable.getPageNumber() + 1, pageable.getPageSize());
        page = mapper.selectPage(page, wrapper);
        return new org.springframework.data.domain.PageImpl<>(page.getRecords(), pageable, page.getTotal());
    }

    @Override
    public List<E> selectAll() {
        return mapper.selectList(null);
    }

    @Override
    public E selectById(Long id) {
        return mapper.selectById(id);
    }

    @Override
    public List<E> selectByIds(List<Long> ids) {
        return mapper.selectBatchIds(ids);
    }

    @Override
    public E save(E entity) {
//        Long id = entity.getId();
//        if (id == null) {
//            mapper.insert(entity);
//        } else {
//            E e = mapper.selectById(id);
//            if (null == e) {
//                mapper.insert(entity);
//            } else {
//                mapper.updateById(entity);
//            }
//        }
        mapper.insertOrUpdate(entity);
        return entity;
    }

    @Override
    public List<E> saveAll(List<E> entityList) {
//        for (E entity : entityList) {
//            if (entity.getId() == null) {
//                mapper.insert(entity);
//            } else {
//                mapper.updateById(entity);
//            }
//        }
        // 重要：默认为1000条，按id区分
        mapper.insertOrUpdate(entityList);
        return entityList;
    }

    @Override
    public void deleteById(Long id) {
        Assert.notNull(id, "id is null");
        mapper.deleteById(id);
    }

    @Override
    public void deleteByIds(List<Long> ids) {
        if (!ObjectUtils.isEmpty(ids)) {
            mapper.deleteByIds(ids);
        }
    }

    /**
     * Transactional
     * REQUIRED(默认)：如果当前存在事务，则加入该事务
     * REQUIRES_NEW：新建事务，挂起当前事务
     * NESTED：嵌套事务
     */
    @Transactional
    @Override
    public List<E> batchSave(List<E> newList,
                             List<E> oldList,
                             Function<E, Object> uniqueIdExtractor,
                             BiConsumer<E, E> propertySetter) {
        BatchSaveComparator<E> object = BatchSaveComparator.getObject(newList, oldList, uniqueIdExtractor, propertySetter);
        List<E> deleteList = object.getDeleteList();
        List<E> saveList = object.getSaveList();

        List<Long> deleteIds = deleteList.stream().map(E::getId).collect(Collectors.toList());
        if (!deleteIds.isEmpty()) {
            mapper.deleteByIds(deleteIds);
        }
        if (!saveList.isEmpty()) {
            // 重要：默认为1000条，按id区分
            mapper.insertOrUpdate(saveList);
            return saveList;
        }
        return null;
    }

}
