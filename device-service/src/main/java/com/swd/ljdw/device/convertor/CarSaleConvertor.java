package com.swd.ljdw.device.convertor;

import com.swd.ljdw.device.entity.dto.res.CarSaleResDto;
import com.swd.ljdw.device.entity.po.CarSale;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2024/5/7
 */
@Mapper
public interface CarSaleConvertor {
    CarSaleConvertor INSTANCE = Mappers.getMapper(CarSaleConvertor.class);

    CarSaleResDto toCarSaleResDto(CarSale carSale);
    List<CarSaleResDto> toCarSaleResDtoList(List<CarSale> carSaleList);
}
