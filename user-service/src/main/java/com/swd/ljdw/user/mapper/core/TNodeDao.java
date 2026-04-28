package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.tree.TNode;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description 树组件用户-设备分组
 * @Author ZCone
 * @Since 2022/11/2 0:54
 */
public interface TNodeDao {

    /**
     * 根据组id查找
     */
    List<TNode> getByGroupId(@Param("groupId") Long groupId);

    /**
     * 根据父id查找
     */
    TNode getByNodeId(@Param("nodeId") Long nodeId);
}
