package com.swd.ljdw.user.convertor;

import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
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


}
