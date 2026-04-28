package com.swd.ljdw.device.convertor;

import com.swd.ljdw.device.entity.dto.res.CarAllocateResDto;
import com.swd.ljdw.device.entity.po.CarAllocate;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2024/5/7
 */
@Mapper
public interface CarAllocateConvertor {
    CarAllocateConvertor INSTANCE = Mappers.getMapper(CarAllocateConvertor.class);

    CarAllocateResDto toCarAllocateResDto(CarAllocate record);
    List<CarAllocateResDto> toCarAllocateResDtoList(List<CarAllocate> records);
}
