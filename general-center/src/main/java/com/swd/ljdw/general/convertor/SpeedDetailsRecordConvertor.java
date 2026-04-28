package com.swd.ljdw.general.convertor;

import com.swd.ljdw.api.pojo.device.RemoteSpeedDetailsExportDto;
import com.swd.ljdw.api.pojo.device.RemoteSpeedDetailsReqDto;
import com.swd.ljdw.general.entity.dto.feign.SpeedingDetailsExportDto;
import com.swd.ljdw.general.entity.dto.feign.SpeedingDetailsReqDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;


/**
 * @author 20438
 */
@Mapper
public interface SpeedDetailsRecordConvertor {
    SpeedDetailsRecordConvertor INSTANCE = Mappers.getMapper(SpeedDetailsRecordConvertor.class);

    RemoteSpeedDetailsReqDto dtoToRemoteResDto(SpeedingDetailsReqDto speedingDetailsReqDto);
    RemoteSpeedDetailsExportDto expDtoToRemoteResDto(SpeedingDetailsExportDto speedingDetailsExportDto);

}
