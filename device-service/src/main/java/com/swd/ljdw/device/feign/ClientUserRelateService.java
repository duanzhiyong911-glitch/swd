package com.swd.ljdw.device.feign;

import com.swd.ljdw.device.entity.pojo.ClientUserRelate;

import java.util.List;

/**
 * @author zcone
 */
public interface ClientUserRelateService {

    List<ClientUserRelate> getByUserId(Long userId);

    ClientUserRelate selectByUserIdAndDeviceId(Long userId, Long deviceId);

}
