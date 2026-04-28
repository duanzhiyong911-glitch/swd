package com.swd.ljdw.device.feign;

import com.swd.ljdw.device.entity.pojo.ClientExpirePosition;

/**
 * @author zcone
 */
public interface ClientExpirePositionService {

    ClientExpirePosition selectByRelateId(Long userRelateId);

}
