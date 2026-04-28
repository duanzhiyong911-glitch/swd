package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.location.position.PositionTotalArchiveDto;
import com.swd.ljdw.device.entity.pojo.PositionTotalArchive;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface PositionTotalArchiveConvertor {

    PositionTotalArchiveConvertor INSTANCE = Mappers.getMapper(PositionTotalArchiveConvertor.class);

    PositionTotalArchiveDto dtoToRemoteDto(PositionTotalArchive positionTotalArchive);

    PositionTotalArchive remoteDtoToDto(PositionTotalArchiveDto positionTotalArchiveDto);

    List<PositionTotalArchive> remoteDtoListToDtoList(List<PositionTotalArchiveDto> positionTotalArchiveDtoList);

}
