package com.swd.ljdw.device.feign;

import com.swd.ljdw.device.entity.pojo.ClientOrder;

/**
 * @author zcone
 */
public interface ToClientOrderService {

    ClientOrder getTryOutOrder(Long carId);

}
