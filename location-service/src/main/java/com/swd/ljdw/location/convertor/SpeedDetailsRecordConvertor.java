package com.swd.ljdw.location.convertor;

import com.swd.ljdw.api.pojo.device.RemoteSpeedDetailsReqDto;
import com.swd.ljdw.location.entity.dto.business.SpeedingDetailsReqDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;


/**
 * @author 20438
 */
@Mapper
public interface SpeedDetailsRecordConvertor {
    SpeedDetailsRecordConvertor INSTANCE = Mappers.getMapper(SpeedDetailsRecordConvertor.class);

    RemoteSpeedDetailsReqDto dtoToRemoteResDto(SpeedingDetailsReqDto speedingDetailsReqDto);

}
