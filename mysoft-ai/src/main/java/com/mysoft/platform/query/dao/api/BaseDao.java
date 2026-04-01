package com.mysoft.platform.query.dao.api;


import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.mysoft.platform.query.dao.entity.IdEntity;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

public interface BaseDao<E extends IdEntity> {

    org.springframework.data.domain.Page<E> selectPage(Wrapper<E> wrapper,
                                                       org.springframework.data.domain.Pageable pageable);

    List<E> selectAll();

    E selectById(Long id);

    List<E> selectByIds(List<Long> ids);

    E save(E entity);

    List<E> saveAll(List<E> entityList);

    void deleteById(Long id);

    void deleteByIds(List<Long> ids);

    /**
     * 用于批量保存
     * 等价于：deleteAll oldList && saveAll newList
     *
     * @param newList           新的数据列表
     * @param oldList           旧的数据列表
     * @param uniqueIdExtractor 于提取实体唯一标识的函数
     * @param propertySetter    用于设置实体属性的函数，接收新实体和旧实体，将旧实体的属性设置到新实体
     * @return E
     */
    List<E> batchSave(List<E> newList,
                      List<E> oldList,
                      Function<E, Object> uniqueIdExtractor,
                      BiConsumer<E, E> propertySetter);

}
