package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.alarm.PushRuleVo;
import com.swd.ljdw.device.entity.pojo.PushRule;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author zcone
 */
@Mapper
public interface PushRuleConvertor {

    PushRuleConvertor INSTANCE = Mappers.getMapper(PushRuleConvertor.class);

    PushRule remotePushRuleVoToPushRule(PushRuleVo pushRuleVo);

}
