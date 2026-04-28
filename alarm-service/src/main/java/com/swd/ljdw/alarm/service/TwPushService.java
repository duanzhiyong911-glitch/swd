package com.swd.ljdw.alarm.service;

import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;

public interface TwPushService {
    void positionPushHandler(PositionDto position, String pushType) throws Exception;
}
