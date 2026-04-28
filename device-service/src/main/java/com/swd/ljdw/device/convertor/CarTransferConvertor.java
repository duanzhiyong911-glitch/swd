package com.swd.ljdw.device.convertor;

import com.swd.ljdw.device.entity.dto.res.CarTransferResDto;
import com.swd.ljdw.device.entity.po.CarTransfer;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2024/5/7
 */
@Mapper
public interface CarTransferConvertor {
    CarTransferConvertor INSTANCE = Mappers.getMapper(CarTransferConvertor.class);

    CarTransferResDto toCarTransferResDto(CarTransfer record);
    List<CarTransferResDto> toCarTransferResDtoList(List<CarTransfer> records);
}
