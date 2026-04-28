package com.swd.ljdw.general.service.mq.remote.oppo.service;


import com.swd.ljdw.general.entity.dto.mq.push.oppo.OppoPushDTO;
import com.swd.ljdw.general.service.mq.remote.common.ResponseDTO;

/**
 * OPPO推送服务
 */
public interface IOppoPushRequestService {
    /**
     * 下发消息
     */
    ResponseDTO pushMessage(OppoPushDTO pushDTO);
}
