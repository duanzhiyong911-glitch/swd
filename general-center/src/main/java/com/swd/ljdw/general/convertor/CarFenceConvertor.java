package com.swd.ljdw.general.convertor;

import com.swd.ljdw.api.pojo.alarm.api.CarFenceEditVO;
import com.swd.ljdw.api.pojo.alarm.api.RemoteCarFenceEditDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author LSY
 * @since 2025/1/3
 */
@Mapper
public interface CarFenceConvertor {
    CarFenceConvertor INSTANCE = Mappers.getMapper(CarFenceConvertor.class);

    RemoteCarFenceEditDto toRemoteCarFenceEditDto(CarFenceEditVO carFenceEditVO);
}
