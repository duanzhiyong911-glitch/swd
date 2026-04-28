package com.swd.ljdw.alarm.service;

import com.swd.ljdw.commons.pojo.TokenUser;

import java.util.Map;

public interface UserCustomeService {

    /**
     * 查询设备所属用户名称
     * @param carIdDeptIdMap  carIdDeptIdMap.put(carId, deptId); carIdDeptIdMap.put(carId, entId);
     * @param userToken
     * @return
     */
    Map<Long, String> getCustomeName(Map<Long, Long> carIdDeptIdMap, TokenUser userToken);
}
