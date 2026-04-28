package com.swd.ljdw.general.convertor;

import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2023/8/28
 */
@Mapper
public interface CarConvertor {
    CarConvertor INSTANCE = Mappers.getMapper(CarConvertor.class);

    CarDto remoteCarResDtoToCarDto(RemoteCarResDto remoteCarResDto);

    List<CarDto> remoteCarResDtoListToCarDtoList(List<RemoteCarResDto> remoteCarResDtoList);
}
