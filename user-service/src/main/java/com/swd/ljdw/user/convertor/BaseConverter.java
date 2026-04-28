package com.swd.ljdw.user.convertor;

import java.util.List;

/**
 * @Description 通用转换器
 * @Author ZCone
 * @Since 2023/8/14 17:25
 */
public interface BaseConverter<E, V> {

    /**
     * 转换实体
     * @param entity 实体
     * @return V
     */
    V toEntity(E entity);

    /**
     * 转换集合
     * @param list list集合
     * @return List<V>
     */
    List<V> toList(List<E> list);

}
