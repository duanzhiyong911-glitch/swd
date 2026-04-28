package com.swd.ljdw.multimedia.convertor;

import com.swd.ljdw.api.pojo.device.RemoteOrderLogResDto;
import com.swd.ljdw.api.pojo.device.RemoteVoiceControlReqDto;
import com.swd.ljdw.multimedia.entity.dto.OrderLog;
import com.swd.ljdw.multimedia.entity.dto.VoiceControlDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author admin
 */
@Mapper
public interface VoiceControlConvertor {

    VoiceControlConvertor INSTANCE = Mappers.getMapper(VoiceControlConvertor.class);

    /**
     * RemoteOrderLogResDto转OrderLog
     * @param voiceControlDto
     * @return
     */
    RemoteVoiceControlReqDto VoiceControlDtoToRemoteVoiceControlReqDto(VoiceControlDto voiceControlDto);


}
