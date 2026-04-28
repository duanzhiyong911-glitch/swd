package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.dto.res.CarStatusVo;
import com.swd.ljdw.api.pojo.device.CarStatusResDto;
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

    CarStatusVo dtoToVo(CarStatusResDto carStatusResDto);

    List<CarStatusVo> dtoListToVoList(List<CarStatusResDto> carStatusResDtoList);
}
