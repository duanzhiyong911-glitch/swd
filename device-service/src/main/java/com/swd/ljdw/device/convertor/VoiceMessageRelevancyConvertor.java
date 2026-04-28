package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceMessageRelevancyDto;
import com.swd.ljdw.device.entity.dto.mid.VoiceMessageRelevancyDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/30 20:03
 */
@Mapper
public interface VoiceMessageRelevancyConvertor {

    VoiceMessageRelevancyConvertor INSTANCE = Mappers.getMapper(VoiceMessageRelevancyConvertor.class);

    RemoteVoiceMessageRelevancyDto dtoToRemoteDto(VoiceMessageRelevancyDto voiceMessageRelevancyDto);

    VoiceMessageRelevancyDto remoteDtoToDto(RemoteVoiceMessageRelevancyDto remoteVoiceMessageRelevancyDto);

}
