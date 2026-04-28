package com.swd.ljdw.multimedia.mapper.core;

import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceMessageRelevancyDto;
import com.swd.ljdw.multimedia.entity.dto.VoiceMessageRelevancyDto;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Component;

@Mapper
@Component
public interface VoiceMessageRelevancyDao {


    Integer insertVoiceMessageRelevancy(RemoteVoiceMessageRelevancyDto voiceMessageRelevancyDto);


    RemoteVoiceMessageRelevancyDto findByImei(RemoteVoiceMessageRelevancyDto voiceMessageRelevancyDto);


    Integer  deleteVoiceMessageRelevancy(VoiceMessageRelevancyDto voiceMessageRelevancyDto);
}
