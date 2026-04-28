package com.swd.ljdw.multimedia.service;


import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceMessageRelevancyDto;
import com.swd.ljdw.multimedia.entity.dto.VoiceMessageRelevancyDto;

public interface VoiceMessageRelevancyService {

    Integer insertVoiceMessageRelevancy(RemoteVoiceMessageRelevancyDto voiceMessageRelevancyDto);

    RemoteVoiceMessageRelevancyDto findByImei(RemoteVoiceMessageRelevancyDto voiceMessageRelevancyDto);

    Integer  deleteVoiceMessageRelevancy(VoiceMessageRelevancyDto voiceMessageRelevancyDto);
}
