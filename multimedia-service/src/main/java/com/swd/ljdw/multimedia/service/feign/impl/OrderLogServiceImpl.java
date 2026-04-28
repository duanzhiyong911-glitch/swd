package com.swd.ljdw.multimedia.service.feign.impl;

import com.swd.ljdw.api.feign.device.RemoteOrderLogService;
import com.swd.ljdw.api.pojo.device.RemoteOrderLogResDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.multimedia.convertor.OrderLogConvertor;
import com.swd.ljdw.multimedia.convertor.VoiceControlConvertor;
import com.swd.ljdw.multimedia.entity.dto.OrderLog;
import com.swd.ljdw.multimedia.entity.dto.VoiceControlDto;
import com.swd.ljdw.multimedia.service.feign.OrderLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class OrderLogServiceImpl implements OrderLogService {

    @Autowired
    private RemoteOrderLogService remoteOrderLogService;

    @Override
    public void insertOnlineByRemote(VoiceControlDto voiceControlDto) {
        remoteOrderLogService.insertOnlineByRemote(VoiceControlConvertor.INSTANCE.VoiceControlDtoToRemoteVoiceControlReqDto(voiceControlDto));
    }

    @Override
    public OrderLog getVoiceLastLog(Long carId, Integer state) {
        JsonResult<RemoteOrderLogResDto> voiceLastLog = remoteOrderLogService.getVoiceLastLog(carId, state);
        return Optional.ofNullable(voiceLastLog)
                .map(JsonResult::getData)
                .map(OrderLogConvertor.INSTANCE::RemoteOrderLogResDtoToOrderLog)
                .orElse(null);
    }

}
