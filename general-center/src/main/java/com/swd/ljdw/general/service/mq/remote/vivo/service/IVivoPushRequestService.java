package com.swd.ljdw.general.service.mq.remote.vivo.service;


import com.swd.ljdw.general.entity.dto.mq.push.vivo.VivoPushDTO;
import com.swd.ljdw.general.service.mq.remote.common.ResponseDTO;

/**
 * VIVO推送服务
 */
public interface IVivoPushRequestService {
    /**
     * 下发消息
     */
    ResponseDTO pushMessage(VivoPushDTO pushDTO);
}
