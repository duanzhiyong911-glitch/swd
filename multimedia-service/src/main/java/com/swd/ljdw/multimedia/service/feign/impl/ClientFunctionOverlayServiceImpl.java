package com.swd.ljdw.multimedia.service.feign.impl;

import com.swd.ljdw.api.feign.function.pack.RemoteClientFunctionOverlayService;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientVoiceBalanceDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientVoiceBalanceVo;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientVoiceUsedDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.multimedia.convertor.ClientFunctionOverlayConvertor;
import com.swd.ljdw.multimedia.entity.pojo.ClientVoiceBalanceVo;
import com.swd.ljdw.multimedia.service.feign.ClientFunctionOverlayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class ClientFunctionOverlayServiceImpl implements ClientFunctionOverlayService {

    @Autowired
    @Lazy
    private RemoteClientFunctionOverlayService remoteClientFunctionOverlayService;

    @Override
    public Boolean validVoiceUnlimited(Long carId, Long funcId, String time) {
        JsonResult<Boolean> jsonResult = remoteClientFunctionOverlayService.validVoiceUnlimited(carId, funcId, time);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public List<ClientVoiceBalanceVo> getAvailableVoices(Long carId, Long funcId, String time) {
        JsonResult<List<RemoteClientVoiceBalanceVo>> jsonResult = remoteClientFunctionOverlayService.getAvailableVoices(carId, funcId, time);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientFunctionOverlayConvertor.INSTANCE::remoteVoiceBalanceVoListToVoList)
                .orElse(null);
    }

    @Override
    public int updateVoiceTime(Long voiceUsedTime, Date updateTime, Long functionOverlayId) {
        RemoteClientVoiceUsedDto updateDto = new RemoteClientVoiceUsedDto();
        updateDto.setFunctionOverlayId(functionOverlayId);
        updateDto.setVoiceUsedTime(voiceUsedTime);
        updateDto.setUpdateTime(updateTime);
        JsonResult<Integer> jsonResult = remoteClientFunctionOverlayService.updateVoiceTime(updateDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(0);
    }

    @Override
    public ClientVoiceBalanceVo getVoiceBalance(Long carId, Long funcId, String time) {
        RemoteClientVoiceBalanceDto voiceBalanceDto = new RemoteClientVoiceBalanceDto();
        voiceBalanceDto.setCarId(carId);
        voiceBalanceDto.setFuncId(funcId);
        voiceBalanceDto.setTime(time);
        JsonResult<RemoteClientVoiceBalanceVo> jsonResult = remoteClientFunctionOverlayService.getVoiceBalance(voiceBalanceDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientFunctionOverlayConvertor.INSTANCE::remoteVoiceBalanceVoToVo)
                .orElse(null);
    }

}
