package com.swd.ljdw.location.service;

import com.swd.ljdw.location.entity.po.Position;

public interface PositionPushService {
    void positionPushHandler(Position position, String pushType) throws Exception;

}
