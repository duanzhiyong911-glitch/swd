package com.swd.ljdw.device.convertor;

import com.swd.ljdw.device.entity.dto.res.CarImportResDto;
import com.swd.ljdw.device.entity.po.CarImport;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2024/5/6
 */
@Mapper
public interface CarImportConvertor {
    CarImportConvertor INSTANCE = Mappers.getMapper(CarImportConvertor.class);

    CarImportResDto toCarImportResDto(CarImport carImport);
    List<CarImportResDto> toCarImportResDtoList(List<CarImport> carImportList);
}
