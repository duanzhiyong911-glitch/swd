package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.dto.req.CarFenceDto;
import com.swd.ljdw.alarm.entity.dto.req.CarFenceEditDto;
import com.swd.ljdw.alarm.entity.dto.res.CarFenceVo;
import com.swd.ljdw.alarm.entity.po.CarFence;
import com.swd.ljdw.api.pojo.alarm.CarFenceRemoteDto;
import com.swd.ljdw.api.pojo.alarm.api.RemoteCarFence;
import com.swd.ljdw.api.pojo.alarm.api.RemoteCarFenceEditDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/8
 */
@Mapper
public interface CarFenceConvertor {
    CarFenceConvertor INSTANCE = Mappers.getMapper(CarFenceConvertor.class);

    CarFenceVo toVo(CarFence carFence);

    List<CarFenceVo> toVoList(List<CarFence> carFenceList);

    CarFence fromDto(CarFenceEditDto carFenceEditDto);

    CarFenceRemoteDto toRemoteDto(CarFence carFence);

    List<CarFenceRemoteDto> toRemoteVoList(List<CarFenceVo> voList);

    List<RemoteCarFence> carFenceVoListToCarFenceList(List<CarFenceVo> records);

    CarFenceDto carFenceVoToCarFenceDto(com.swd.ljdw.api.pojo.alarm.api.CarFenceVo fenceVo);

    CarFenceEditDto remoteCarFenceEditDtoToCarFenceEditDto(RemoteCarFenceEditDto remoteCarFenceEditDto);
}
