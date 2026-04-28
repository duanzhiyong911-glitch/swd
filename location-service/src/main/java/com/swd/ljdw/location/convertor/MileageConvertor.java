package com.swd.ljdw.location.convertor;

import com.swd.ljdw.api.pojo.location.mileage.RemoteMileageStaDto;
import com.swd.ljdw.location.entity.dto.mileage.MileageStaDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @Description MileageConvertor
 * @Author wangyi
 * @Date 2025-02-19
 */
@Mapper
public interface MileageConvertor {
    MileageConvertor INSTANCE = Mappers.getMapper(MileageConvertor.class);
    
    RemoteMileageStaDto toRemoteDto(MileageStaDto MileageStaDto);
}
