package com.swd.ljdw.commons.sync.enterprise.service;

import com.swd.ljdw.commons.pojo.sync.SyncEnterpriseJoinMsg;

/**
 * @author LSY
 * @since 2024/12/30
 */
public interface EnterpriseJoinService {
    void sync(SyncEnterpriseJoinMsg message);

    String getParentLinkByEntId(Long entId);
}
