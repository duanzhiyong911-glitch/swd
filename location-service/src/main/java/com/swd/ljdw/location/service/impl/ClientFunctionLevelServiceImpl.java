package com.swd.ljdw.location.service.impl;

import com.swd.ljdw.api.feign.function.pack.RemoteClientFunctionLevelService;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientTrackRangeVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.location.convertor.ClientFunctionLevelConvertor;
import com.swd.ljdw.location.entity.dto.appToClient.res.ClientTrackRangeVo;
import com.swd.ljdw.location.service.ClientFunctionLevelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class ClientFunctionLevelServiceImpl implements ClientFunctionLevelService {

    @Autowired
    private RemoteClientFunctionLevelService remoteClientFunctionLevelService;

    @Override
    public ClientTrackRangeVo getTrackUsedDay(Long carId) {
        JsonResult<RemoteClientTrackRangeVo> jsonResult = remoteClientFunctionLevelService.getTrackUsedDay(carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientFunctionLevelConvertor.INSTANCE::remoteVoToVo)
                .orElse(null);
    }

}
