package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.dto.res.AlarmGroupByCarVo;
import com.swd.ljdw.api.pojo.alarm.AlarmCountVo;
import com.swd.ljdw.api.pojo.alarm.RemoteAlarmGroupByCarVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @Description AlarmGroupConvertor
 * @Author wangyi
 * @Date 2025-02-15
 */
@Mapper
public interface AlarmGroupConvertor {
    AlarmGroupConvertor INSTANCE = Mappers.getMapper(AlarmGroupConvertor.class);
    
    List<RemoteAlarmGroupByCarVo> alarmGroupToRemote(List<AlarmGroupByCarVo> alarmGroupByCars);
    
    List<AlarmCountVo> alarmCountToRemote(List<AlarmCountVo> alarmCountVos);
}
