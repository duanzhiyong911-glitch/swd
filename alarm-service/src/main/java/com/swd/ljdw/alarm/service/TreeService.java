package com.swd.ljdw.alarm.service;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/17
 */
public interface TreeService {
    /**
     * 检查对节点是否有操作权限
     * @param currentGroupId
     * @param nodeId
     */
    void nodeAuthCheck(Long currentGroupId,Long nodeId);

    /**
     * 检查组是否有操作权限
     * @param currentGroupId
     * @param targetGroupId
     */
    void groupAuthCheck(Long currentGroupId,Long targetGroupId);

    Boolean NodeAuthCheck(Long currentGroupId, Long nodeId);

    Boolean GroupAuthCheck(Long currentGroupId, Long targetGroupId);

    List<Long> getNodeParentList(Long carId);
}
