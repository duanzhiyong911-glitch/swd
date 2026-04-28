package com.swd.ljdw.user.service;

import com.swd.ljdw.user.entity.pojo.CarJoin;

/**
 * @author zcone
 */
public interface CarJoinUserService {

    CarJoin getByCarId(Long carId);

}
