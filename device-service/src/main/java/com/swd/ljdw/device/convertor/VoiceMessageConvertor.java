package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceMessageDto;
import com.swd.ljdw.device.entity.dto.mid.VoiceMessageDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/30 19:47
 */
@Mapper
public interface VoiceMessageConvertor {

    VoiceMessageConvertor INSTANCE = Mappers.getMapper(VoiceMessageConvertor.class);

    RemoteVoiceMessageDto dtoToRemoteDto(VoiceMessageDto voiceMessageDto);

    VoiceMessageDto remoteDtoToDto(RemoteVoiceMessageDto remoteVoiceMessageDto);

}
