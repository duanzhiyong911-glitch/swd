package com.swd.ljdw.device.feign;

import com.swd.ljdw.device.entity.pojo.PushRule;

/**
 * @author zcone
 */
public interface PushRuleService {

    PushRule getByPushType(Long userId, Integer userType, Integer pushType);

}
