package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.user.entity.pojo.CarJoin;
import com.swd.ljdw.user.mapper.core.CarJoinUserMapper;
import com.swd.ljdw.user.service.CarJoinUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author zcone
 */
@Service
public class CarJoinUserServiceImpl implements CarJoinUserService {

    @Autowired
    private CarJoinUserMapper carJoinUserMapper;

    @Override
    public CarJoin getByCarId(Long carId) {
        return carJoinUserMapper.getByCarId(carId);
    }

}
