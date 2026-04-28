package com.swd.ljdw.function.pack.convertor;

import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;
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
    
    List<RemoteCarResDto> remoteDtoListToResList(List<CarDto> remoteCarResDtoList);


}
