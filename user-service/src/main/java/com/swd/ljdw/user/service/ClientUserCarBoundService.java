package com.swd.ljdw.user.service;

import com.swd.ljdw.api.pojo.device.RemoteClientUserCarBoundQueryDto;
import com.swd.ljdw.user.entity.pojo.ToClientUserCarBound;

import java.util.List;

/**
 * @author zcone
 */
public interface ClientUserCarBoundService {

    Long getBoundUserIdByCarId(Long carId);

    List<Long> getCarIdsByUserId(Long userId);

    int batchUpdate(List<Long> boundCarIds, Long userId, Integer isBound, String updateTime);

    List<ToClientUserCarBound> getBoundList(RemoteClientUserCarBoundQueryDto queryDto);

}
