package com.mysoft.platform.query;


import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 批量保存对象，用于处理新增、更新和删除操作的集合.
 *
 * @author wgq
 * @since 2026/1/26 9:51
 */
@Getter
@Setter
public class BatchSaveComparator<E> {

    private List<E> deleteList;
    private List<E> saveList;

    /**
     * 获取批量保存对象，用于比较新旧数据列表并生成需要删除、新增和更新的数据
     *
     * @param newList           新的数据列表
     * @param oldList           旧的数据列表
     * @param uniqueIdExtractor 用于提取实体唯一标识的函数
     * @param propertySetter    用于设置实体属性的函数，接收新实体和旧实体，将旧实体的属性设置到新实体
     * @param <E>               实体类型
     * @return 批量保存对象，包含待删除和待保存的数据
     */
    public static <E> BatchSaveComparator<E> getObject(List<E> newList,
                                                       List<E> oldList,
                                                       Function<E, Object> uniqueIdExtractor,
                                                       BiConsumer<E, E> propertySetter) {

        if (newList == null) {
            newList = new ArrayList<>();
        }
        if (oldList == null) {
            oldList = new ArrayList<>();
        }

        // 构建ID到实体的映射表
        Map<Object, E> oldMap = oldList.stream()
                .filter(Objects::nonNull)
                .filter(item -> uniqueIdExtractor.apply(item) != null)
                .collect(Collectors.toMap(uniqueIdExtractor, item -> item));

        Map<Object, E> newMap = newList.stream()
                .filter(Objects::nonNull)
                .filter(item -> uniqueIdExtractor.apply(item) != null)
                .collect(Collectors.toMap(uniqueIdExtractor, item -> item));

        // 待删除数据
        List<E> deleteList = new ArrayList<>();
        // 待更新数据
        List<E> updateList = new ArrayList<>();

        for (E oldItem : oldList) {
            Object uniqueId = uniqueIdExtractor.apply(oldItem);
            if (!newMap.containsKey(uniqueId)) {
                deleteList.add(oldItem);
            } else {
                E newItem = newMap.get(uniqueId);
                propertySetter.accept(newItem, oldItem);
                updateList.add(newItem);
            }
        }

        // 待新增数据
        List<E> insertList = new ArrayList<>();
        for (E newItem : newList) {
            Object uniqueId = uniqueIdExtractor.apply(newItem);
            if (uniqueId == null || !oldMap.containsKey(uniqueId)) {
                propertySetter.accept(newItem, null);
                insertList.add(newItem);
            }
        }

        BatchSaveComparator<E> object = new BatchSaveComparator<>();
        object.setDeleteList(deleteList);

        List<E> saveList = new ArrayList<>();
        saveList.addAll(insertList);
        saveList.addAll(updateList);
        object.setSaveList(saveList);
        return object;
    }
}
