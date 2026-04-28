package com.swd.ljdw.user.convertor;

import com.swd.ljdw.api.pojo.alarm.ActivityUserMsgDigestVo;
import com.swd.ljdw.api.pojo.alarm.AlarmCountVo;
import com.swd.ljdw.user.entity.dto.mid.ActivityUserMsgDigestDto;
import com.swd.ljdw.user.entity.dto.mid.AlarmCountDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface CarAlarmConvertor {

    CarAlarmConvertor INSTANCE = Mappers.getMapper(CarAlarmConvertor.class);

    List<AlarmCountDto> remoteVoListToDtoList(List<AlarmCountVo> alarmCountVoList);

    List<ActivityUserMsgDigestDto> remoteDigestVoListToDigestDtoList(List<ActivityUserMsgDigestVo> activityUserMsgDigestVoList);

}
