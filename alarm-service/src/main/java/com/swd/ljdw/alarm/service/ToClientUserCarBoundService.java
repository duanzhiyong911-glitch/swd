package com.swd.ljdw.alarm.service;

import java.util.List;

/**
 * @author zcone
 */
public interface ToClientUserCarBoundService {

    /**
     * 获取C端用户绑定的车辆id
     *
     * @param userId 用户id
     * @return carIds
     */
    List<Long> getCarIdsByUserId(Long userId);

}
