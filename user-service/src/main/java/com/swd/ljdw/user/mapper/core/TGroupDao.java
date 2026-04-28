package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.tree.TGroup;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description 树组件用户组
 * @Author ZCone
 * @Since 2022/11/2 0:53
 */
public interface TGroupDao {

    /**
     * 根据组id查找
     */
    TGroup getByGroupId(@Param("groupId") Long groupId);

    /**
     * 根据父id查找
     */
    List<TGroup> getByParentId(@Param("parentId") Long parentId);

    /**
     * 根据组id获取父id
     */
    Long getParentIdByGroupId(@Param("groupId") Long groupId);

    /**
     * 根据父id获取组id
     */
    List<Long> getGroupIdsByParentId(@Param("parentId") Long parentId);
}
