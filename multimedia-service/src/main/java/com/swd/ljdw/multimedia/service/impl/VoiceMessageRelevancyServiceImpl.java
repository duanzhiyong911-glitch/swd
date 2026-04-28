package com.swd.ljdw.multimedia.service.impl;

import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceMessageRelevancyDto;
import com.swd.ljdw.multimedia.entity.dto.VoiceMessageRelevancyDto;
import com.swd.ljdw.multimedia.mapper.core.VoiceMessageRelevancyDao;
import com.swd.ljdw.multimedia.service.VoiceMessageRelevancyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class VoiceMessageRelevancyServiceImpl implements VoiceMessageRelevancyService {

    @Autowired
    private VoiceMessageRelevancyDao voiceMessageRelevancyDao;

    @Override
    public Integer insertVoiceMessageRelevancy(RemoteVoiceMessageRelevancyDto voiceMessageRelevancyDto) {
        return voiceMessageRelevancyDao.insertVoiceMessageRelevancy(voiceMessageRelevancyDto);
    }

    @Override
    public RemoteVoiceMessageRelevancyDto findByImei(RemoteVoiceMessageRelevancyDto voiceMessageRelevancyDto) {
        return voiceMessageRelevancyDao.findByImei(voiceMessageRelevancyDto);
    }

    @Override
    public Integer deleteVoiceMessageRelevancy(VoiceMessageRelevancyDto voiceMessageRelevancyDto) {
        return voiceMessageRelevancyDao.deleteVoiceMessageRelevancy(voiceMessageRelevancyDto);
    }
}
