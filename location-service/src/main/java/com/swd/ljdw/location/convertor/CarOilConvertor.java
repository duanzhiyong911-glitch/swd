package com.swd.ljdw.location.convertor;

import com.swd.ljdw.api.pojo.device.RemoteCarOilResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.location.feign.dto.CarOilDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2023/8/22
 */
@Mapper
public interface CarOilConvertor {
    CarOilConvertor INSTANCE = Mappers.getMapper(CarOilConvertor.class);

    CarOilDto remoteResDtoToDto(RemoteCarOilResDto remoteCarResDto);

}
