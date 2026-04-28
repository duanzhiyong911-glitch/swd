package com.swd.ljdw.multimedia.convertor;

import com.swd.ljdw.api.pojo.device.RemoteCarImeiDto;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.multimedia.entity.dto.CarDto;
import com.swd.ljdw.multimedia.entity.dto.CarImeiDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface CarConvertor {

    CarConvertor INSTANCE = Mappers.getMapper(CarConvertor.class);

    CarDto remoteDtoToDto(RemoteCarResDto remoteCarResDto);

    List<CarDto> remoteDtoListToDtoList(List<RemoteCarResDto> remoteCarResDtoList);

    List<CarImeiDto>  remoteCarImeiToDto(List<RemoteCarImeiDto> remoteCarImeiDtoList);
}
