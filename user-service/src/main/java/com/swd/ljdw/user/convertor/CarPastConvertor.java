package com.swd.ljdw.user.convertor;

import com.swd.ljdw.api.pojo.device.RemoteCarPastResDto;
import com.swd.ljdw.user.entity.dto.mid.CarPastDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface CarPastConvertor {

    CarPastConvertor INSTANCE = Mappers.getMapper(CarPastConvertor.class);

    CarPastDto remoteDtoToDto(RemoteCarPastResDto remoteCarPastResDto);

    List<CarPastDto> remoteDtoListToDtoList(List<RemoteCarPastResDto> remoteCarPastResDtoList);

}
