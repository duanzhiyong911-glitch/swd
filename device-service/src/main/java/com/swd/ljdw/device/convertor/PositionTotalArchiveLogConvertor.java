package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.location.position.PositionTotalArchiveLogDto;
import com.swd.ljdw.device.entity.pojo.PositionTotalArchiveLog;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface PositionTotalArchiveLogConvertor {

    PositionTotalArchiveLogConvertor INSTANCE = Mappers.getMapper(PositionTotalArchiveLogConvertor.class);

    PositionTotalArchiveLogDto dtoToRemoteDto(PositionTotalArchiveLog positionTotalArchiveLog);

    List<PositionTotalArchiveLog> remoteDtoListToDtoList(List<PositionTotalArchiveLogDto> positionTotalArchiveLogDtoList);

}
