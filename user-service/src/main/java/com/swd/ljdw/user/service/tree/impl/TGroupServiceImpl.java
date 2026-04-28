package com.swd.ljdw.user.service.tree.impl;

import com.swd.ljdw.user.mapper.core.TGroupDao;
import com.swd.ljdw.user.entity.pojo.tree.TGroup;
import com.swd.ljdw.user.service.tree.TGroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

/**
 * @Description 树组件用户组
 * @Author ZCone
 * @Since 2022/11/2 1:12
 */
@Service
public class TGroupServiceImpl implements TGroupService {

    @Autowired
    private TGroupDao tGroupDao;

    @Override
    public TGroup getByGroupId(Long groupId) {
        return tGroupDao.getByGroupId(groupId);
    }

    @Override
    public List<TGroup> getByParentId(Long parentId) {
        return tGroupDao.getByParentId(parentId);
    }

    @Override
    public LinkedList<Long> getParentIds(Long groupId) {
        //父id列表
        LinkedList<Long> pids = new LinkedList<>();

        if (Objects.isNull(groupId)) {
            return null;
        }
        //限制树深度不超过100，超过100需要重新设计
        for (int i = 0; i < 100; i++) {
            if (groupId == 1) {
                pids.add(groupId);
                break;
            }
            Long parentIdByGroupId = tGroupDao.getParentIdByGroupId(groupId);
            // parentIdByGroupId == 1 最顶级
            if (parentIdByGroupId == null || parentIdByGroupId == 0) {
                break;
            }
            pids.add(parentIdByGroupId);
            groupId = parentIdByGroupId;
        }
        return pids;
    }

}
