package com.swd.ljdw.general.service;

import com.swd.ljdw.general.entity.dto.mq.AppPushMsgDto;

/**
 * @author LSY
 * @since 2023/10/31
 */
public interface PushService {
    void sendToRegistrationId(AppPushMsgDto appPushMsgDto);
    
    void handlePush(AppPushMsgDto appPushMsgDto);
}
