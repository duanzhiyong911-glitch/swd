package com.swd.ljdw.function.pack.service.feign;

import com.swd.ljdw.function.pack.entity.pojo.car.ToClientCarServiceVo;

import java.util.Date;

/**
 * @author zcone
 */
public interface ClientCarServiceService {

    ToClientCarServiceVo getByCarId(Long carId);

    void updateExpTime(Long carId, Date expTime);

    void updateCarServiceInfo(Long carId);

}
