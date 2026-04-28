package com.swd.ljdw.user.service.tree;

import com.swd.ljdw.user.entity.pojo.tree.TNode;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/11/2 1:12
 */
public interface TNodeService {

    /**
     * 根据组id查找
     */
    List<TNode> getByGroupId(Long groupId);

    /**
     * 根据父id查找
     */
    TNode getByNodeId(Long nodeId);
}
