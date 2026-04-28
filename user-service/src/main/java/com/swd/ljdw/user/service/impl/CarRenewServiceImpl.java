package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.api.feign.device.RemoteCarRenewService;
import com.swd.ljdw.api.pojo.device.RemoteCarRenewMsgReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarRenewMsgResDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.service.CarRenewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zcone
 */
@Service("carRenewService")
public class CarRenewServiceImpl implements CarRenewService {

    @Autowired
    private RemoteCarRenewService remoteCarRenewService;

    @Override
    public JsonResult<List<RemoteCarRenewMsgResDto>> getRenewMsgByDetailId(RemoteCarRenewMsgReqDto reqDto) {
        return remoteCarRenewService.getRenewMsgByDetailId(reqDto);
    }

}
