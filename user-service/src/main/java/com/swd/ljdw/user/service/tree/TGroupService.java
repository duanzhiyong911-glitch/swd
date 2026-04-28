package com.swd.ljdw.user.service.tree;

import com.swd.ljdw.user.entity.pojo.tree.TGroup;

import java.util.LinkedList;
import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/11/2 1:12
 */
public interface TGroupService {

    /**
     * 根据组id查找
     */
    TGroup getByGroupId(Long groupId);

    /**
     * 根据父id查找
     */
    List<TGroup> getByParentId(Long parentId);

    /**
     * 获取所有用户上级
     */
    LinkedList<Long> getParentIds(Long groupId);

}
