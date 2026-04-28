package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.dto.res.CarGroupVo;
import com.swd.ljdw.api.pojo.device.RemoteGetCarGroupResDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2023/8/24
 */
@Mapper
public interface CarGroupConvertor {
    CarGroupConvertor INSTANCE = Mappers.getMapper(CarGroupConvertor.class);

    CarGroupVo dtoToVo(RemoteGetCarGroupResDto remoteGetCarGroupResDto);

    List<CarGroupVo> dtoListToVoList(List<RemoteGetCarGroupResDto> remoteGetCarGroupResDtoList);
}
