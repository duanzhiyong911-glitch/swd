package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.api.feign.multimedia.RemoteVoiceMessageRelevancyService;
import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceMessageRelevancyDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.convertor.VoiceMessageRelevancyConvertor;
import com.swd.ljdw.device.entity.dto.mid.VoiceMessageRelevancyDto;
import com.swd.ljdw.device.service.VoiceMessageRelevancyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class VoiceMessageRelevancyServiceImpl implements VoiceMessageRelevancyService {

    @Autowired
    private RemoteVoiceMessageRelevancyService remotevoiceMessageRelevancyService;

    @Override
    public void insertVoiceMessageRelevancy(VoiceMessageRelevancyDto voiceMessageRelevancy) {
        remotevoiceMessageRelevancyService.insertVoiceMessageRelevancy(VoiceMessageRelevancyConvertor.INSTANCE.dtoToRemoteDto(voiceMessageRelevancy));
    }

    @Override
    public VoiceMessageRelevancyDto findByImei(VoiceMessageRelevancyDto voiceMessageRelevancy) {
        JsonResult<RemoteVoiceMessageRelevancyDto> jsonResult = remotevoiceMessageRelevancyService.findByImei(VoiceMessageRelevancyConvertor.INSTANCE.dtoToRemoteDto(voiceMessageRelevancy));
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(VoiceMessageRelevancyConvertor.INSTANCE::remoteDtoToDto)
                .orElse(null);
    }

}
