package com.swd.ljdw.location.convertor;

import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2023/8/22
 */
@Mapper
public interface CarConvertor {
    CarConvertor INSTANCE = Mappers.getMapper(CarConvertor.class);

    CarDto remoteResDtoToDto(RemoteCarResDto remoteCarResDto);

    List<CarDto> dtoListToVoList(List<RemoteCarResDto> remoteCarResDtoList);

}
