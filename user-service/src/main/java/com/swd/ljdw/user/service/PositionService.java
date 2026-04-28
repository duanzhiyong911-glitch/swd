package com.swd.ljdw.user.service;

import com.swd.ljdw.api.pojo.location.mileage.MileageData;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.pojo.User;

/**
 * 位置轨迹service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface PositionService {

    String getAddressByOSM(Double lat, Double lon);

    MileageData mileageStaData(Long carId, String startTime, String endTime, TokenUser user);

}