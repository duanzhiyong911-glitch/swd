package com.swd.ljdw.commons.sync.car.service;

import com.swd.ljdw.commons.pojo.sync.SyncCarJoinMsg;

/**
 * @author LSY
 * @since 2024/12/30
 */
public interface CarJoinService {
    void sync(SyncCarJoinMsg message);
}
