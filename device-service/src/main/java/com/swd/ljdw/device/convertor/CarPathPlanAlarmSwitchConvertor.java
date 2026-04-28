package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.alarm.CarPathPlanAlarmVo;
import com.swd.ljdw.device.entity.dto.mid.CarPathPlanAlarmDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/30 17:14
 */
@Mapper
public interface CarPathPlanAlarmSwitchConvertor {

    CarPathPlanAlarmSwitchConvertor INSTANCE = Mappers.getMapper(CarPathPlanAlarmSwitchConvertor.class);

    CarPathPlanAlarmDto remoteVoToDto(CarPathPlanAlarmVo carPathPlanAlarmVo);

}
