package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.dto.mid.CarFenceSta;
import com.swd.ljdw.alarm.entity.dto.req.CarFenceEditDto;
import com.swd.ljdw.alarm.entity.dto.res.CarFenceVo;
import com.swd.ljdw.alarm.entity.po.CarFence;
import com.swd.ljdw.api.pojo.alarm.CarFenceStaDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/8
 */
@Mapper
public interface CarFenceStaConvertor {
    CarFenceStaConvertor INSTANCE = Mappers.getMapper(CarFenceStaConvertor.class);

    CarFenceStaDto toDto(CarFenceSta carFenceSta);

    List<CarFenceStaDto> toDtoList(List<CarFenceSta> carFenceStaList);

}
