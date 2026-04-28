package com.swd.ljdw.user.service;

import com.swd.ljdw.user.entity.pojo.ToClientCarServiceVo;

/**
 * @author zcone
 */
public interface ClientCarServiceService {

    ToClientCarServiceVo getByCarId(Long carId);

}
