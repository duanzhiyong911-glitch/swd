package com.swd.ljdw.device.feign.impl;

import com.swd.ljdw.api.feign.function.pack.RemoteClientFunctionOverlayService;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientFunctionOverlayUpdateDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientVoiceBalanceVo;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientVoiceQualityDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientVoiceQualityVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.convertor.ClientFunctionOverlayConvertor;
import com.swd.ljdw.device.entity.pojo.ClientVoiceBalanceVo;
import com.swd.ljdw.device.entity.pojo.ToClientFunctionVo;
import com.swd.ljdw.device.feign.ClientFunctionOverlayService;
import org.springframework.beans.factory.annotation.Autowired;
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
    private RemoteClientFunctionOverlayService remoteClientFunctionOverlayService;

    @Override
    public ToClientFunctionVo getVoiceBalance(Long carId, Integer voiceQuality, Long userId) {
        RemoteClientVoiceQualityDto dto = new RemoteClientVoiceQualityDto();
        dto.setCarId(carId);
        dto.setVoiceQuality(voiceQuality);
        dto.setUserId(userId);
        JsonResult<RemoteClientVoiceQualityVo> jsonResult = remoteClientFunctionOverlayService.getVoiceBalanceByQuality(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientFunctionOverlayConvertor.INSTANCE::remoteVoToVo)
                .orElse(null);
    }

    @Override
    public void updateExpTime(Long id, Date expTime) {
        RemoteClientFunctionOverlayUpdateDto updateDto = new RemoteClientFunctionOverlayUpdateDto();
        updateDto.setId(id);
        updateDto.setExpTime(expTime);
        remoteClientFunctionOverlayService.updateExpTime(updateDto);
    }

    @Override
    public List<ClientVoiceBalanceVo> getAvailableVoices(Long carId, Long funcId, String time) {
        JsonResult<List<RemoteClientVoiceBalanceVo>> jsonResult = remoteClientFunctionOverlayService.getAvailableVoices(carId, funcId, time);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientFunctionOverlayConvertor.INSTANCE::remoteVoiceBalanceVoListToVoList)
                .orElse(null);
    }



}
