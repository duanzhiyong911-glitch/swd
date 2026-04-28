package com.swd.ljdw.user.service.tree.impl;

import com.swd.ljdw.user.mapper.core.TNodeDao;
import com.swd.ljdw.user.entity.pojo.tree.TNode;
import com.swd.ljdw.user.service.tree.TNodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description 树组件用户-设备分组
 * @Author ZCone
 * @Since 2022/11/2 1:13
 */
@Service
public class TNodeServiceImpl implements TNodeService {

    @Autowired
    private TNodeDao tNodeDao;

    @Override
    public List<TNode> getByGroupId(Long groupId) {
        return tNodeDao.getByGroupId(groupId);
    }

    @Override
    public TNode getByNodeId(Long nodeId) {
        return tNodeDao.getByNodeId(nodeId);
    }
}
