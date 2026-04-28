package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.dto.res.CarRouteAlarmVo;
import com.swd.ljdw.alarm.entity.po.MachineAlarm;
import com.swd.ljdw.api.pojo.alarm.MachineAlarmVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

/**
 * @author 50121
 * @since 2023/8/25
 */
@Mapper
public interface MachineAlarmConvertor {
    MachineAlarmConvertor INSTANCE = Mappers.getMapper(MachineAlarmConvertor.class);

    com.swd.ljdw.api.pojo.alarm.MachineAlarmVo toVo(MachineAlarm machineAlarm);


    @Mappings({
            @Mapping(target = "pointTime", source = "pointTime", dateFormat = "yyyy-MM-dd HH:mm:ss")
    })
    CarRouteAlarmVo toCarRrouteAlarmVo(MachineAlarmVo machineAlarm);
}
