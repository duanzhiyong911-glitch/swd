package com.swd.ljdw.device.feign.impl;

import com.swd.ljdw.api.feign.function.pack.RemoteClientOrderService;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientOrderVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.convertor.ClientOrderConvertor;
import com.swd.ljdw.device.entity.pojo.ClientOrder;
import com.swd.ljdw.device.feign.ToClientOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class ToClientOrderServiceImpl implements ToClientOrderService {

    @Autowired
    private RemoteClientOrderService remoteClientOrderService;

    @Override
    public ClientOrder getTryOutOrder(Long carId) {
        JsonResult<RemoteClientOrderVo> jsonResult = remoteClientOrderService.getTryOutOrder(carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientOrderConvertor.INSTANCE::remoteVoToPo)
                .orElse(null);
    }

}
