package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.dto.req.CarFenceAlarmDetailDto;
import com.swd.ljdw.alarm.entity.dto.res.CarFenceAlarmVo;
import com.swd.ljdw.alarm.entity.po.CarFenceAlarm;
import com.swd.ljdw.api.pojo.alarm.api.RemoteCarFenceAlarmDetailDto;
import com.swd.ljdw.api.pojo.alarm.api.RemoteCarFenceAlarmVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2023/8/26
 */
@Mapper
public interface CarFenceAlarmConvertor {
    CarFenceAlarmConvertor INSTANCE = Mappers.getMapper(CarFenceAlarmConvertor.class);

    CarFenceAlarmVo toVo(CarFenceAlarm carFenceAlarm);

    @Mapping(target = "entId", source = "userId")
    CarFenceAlarmDetailDto carFenceAlarmDetailDtoFromRemoteCarFenceAlarmDetailDto(RemoteCarFenceAlarmDetailDto carFenceAlarmDetailDto);

    List<RemoteCarFenceAlarmVo> carFenceAlarmVoListToRemoteCarFenceAlarmVoList(List<CarFenceAlarmVo> records);
}
