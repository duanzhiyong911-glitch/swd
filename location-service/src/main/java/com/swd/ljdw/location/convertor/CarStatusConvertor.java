package com.swd.ljdw.location.convertor;

import com.swd.ljdw.api.pojo.device.CarStatusResDto;
import com.swd.ljdw.location.feign.dto.CarStatusDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2023/8/24
 */
@Mapper
public interface CarStatusConvertor {
    CarStatusConvertor INSTANCE = Mappers.getMapper(CarStatusConvertor.class);
    List<CarStatusDto> dtoListToVoList(List<CarStatusResDto> carStatusResDtoList);
}
