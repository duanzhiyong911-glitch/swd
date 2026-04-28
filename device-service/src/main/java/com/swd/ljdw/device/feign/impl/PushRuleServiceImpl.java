package com.swd.ljdw.device.feign.impl;

import com.swd.ljdw.api.feign.alarm.RemotePushRuleService;
import com.swd.ljdw.api.pojo.alarm.GetByPushTypeDto;
import com.swd.ljdw.api.pojo.alarm.PushRuleVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.convertor.PushRuleConvertor;
import com.swd.ljdw.device.entity.pojo.PushRule;
import com.swd.ljdw.device.feign.PushRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class PushRuleServiceImpl implements PushRuleService {

    @Autowired
    private RemotePushRuleService remotePushRuleService;

    @Override
    public PushRule getByPushType(Long fkId, Integer fkIdType, Integer pushType) {
        GetByPushTypeDto dto = new GetByPushTypeDto();
        dto.setFkId(fkId);
        dto.setFkIdType(fkIdType);
        dto.setPushType(pushType);
        JsonResult<PushRuleVo> jsonResult = remotePushRuleService.getByPushTypeFeign(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(PushRuleConvertor.INSTANCE::remotePushRuleVoToPushRule)
                .orElse(null);
    }

}
