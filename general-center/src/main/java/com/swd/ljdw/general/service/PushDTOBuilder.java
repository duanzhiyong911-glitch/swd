package com.swd.ljdw.general.service;


import com.swd.ljdw.general.entity.dto.mq.AppPushMsgDto;
import com.swd.ljdw.general.entity.dto.mq.push.PushDTO;

import java.util.Map;

/**
 * 推送信息构建器
 */
@FunctionalInterface
public interface PushDTOBuilder {
    PushDTO build(AppPushMsgDto appPushMsgDto, String topic, Object... otherParams);
}
