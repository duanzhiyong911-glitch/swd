package com.swd.ljdw.device.feign.impl;

import com.swd.ljdw.api.feign.function.pack.RemoteClientFunctionLevelService;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientFunctionLevelUpdateDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientFunctionLevelVo;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientTrackRangeVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.convertor.ClientFunctionLevelConvertor;
import com.swd.ljdw.device.entity.pojo.ClientFunctionLevel;
import com.swd.ljdw.device.entity.pojo.ClientTrackRangeVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class ClientFunctionLevelServiceImpl implements ClientFunctionLevelService {

    @Autowired
    private RemoteClientFunctionLevelService remoteClientFunctionLevelService;

    @Override
    public List<ClientFunctionLevel> getFuncParamByFuncCode(Long carId, Long funcId, String time) {
        JsonResult<List<RemoteClientFunctionLevelVo>> jsonResult = remoteClientFunctionLevelService.getFuncParamByFuncCode(carId, funcId, time);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientFunctionLevelConvertor.INSTANCE::remoteVoListToPoList)
                .orElse(null);
    }

    @Override
    public ClientTrackRangeVo getTrackUsedDay(Long carId) {
        JsonResult<RemoteClientTrackRangeVo> jsonResult = remoteClientFunctionLevelService.getTrackUsedDay(carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientFunctionLevelConvertor.INSTANCE::remoteTrackRangeVoToVo)
                .orElse(null);
    }

    @Override
    public void updateExpTime(Long id, Date expTime) {
        RemoteClientFunctionLevelUpdateDto updateDto = new RemoteClientFunctionLevelUpdateDto();
        updateDto.setId(id);
        updateDto.setExpTime(expTime);
        remoteClientFunctionLevelService.updateExpTime(updateDto);
    }

}
