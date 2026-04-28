package com.swd.ljdw.device.service;

import com.swd.ljdw.device.entity.dto.mid.VoiceMessageRelevancyDto;

public interface VoiceMessageRelevancyService {

    void insertVoiceMessageRelevancy(VoiceMessageRelevancyDto voiceMessageRelevancy);

    VoiceMessageRelevancyDto findByImei(VoiceMessageRelevancyDto voiceMessageRelevancy);
}
