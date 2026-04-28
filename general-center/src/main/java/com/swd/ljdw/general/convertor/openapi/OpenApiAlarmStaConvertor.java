package com.swd.ljdw.general.convertor.openapi;

import com.swd.ljdw.api.pojo.alarm.AlarmCountVo;
import com.swd.ljdw.api.pojo.alarm.MachineAlarmVo;
import com.swd.ljdw.api.pojo.alarm.RemoteAlarmGroupByCarVo;
import com.swd.ljdw.general.entity.openapi.vo.OpenApiAlarmGroupByCarVo;
import com.swd.ljdw.general.entity.openapi.vo.OpenApiMachineAlarmVo;
import com.swd.ljdw.general.entity.pojo.AlarmCount;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @Description OpenApiAlarmStaConvertor
 * @Author wangyi
 * @Date 2025-02-15
 */
@Mapper
public interface OpenApiAlarmStaConvertor {
    OpenApiAlarmStaConvertor INSTANCE = Mappers.getMapper(OpenApiAlarmStaConvertor.class);
    
    List<OpenApiMachineAlarmVo> remoteMachenAlarmToOpenApiVo(List<MachineAlarmVo> machineAlarmVos);
    
    List<OpenApiAlarmGroupByCarVo> remoteAlarmGroupByCarToOpenApiVo(List<RemoteAlarmGroupByCarVo> alarmGroupByCarVos);
    
    List<AlarmCount> remoteAlarmCountToOpenApiVo(List<AlarmCountVo> alarmCounts);
}
