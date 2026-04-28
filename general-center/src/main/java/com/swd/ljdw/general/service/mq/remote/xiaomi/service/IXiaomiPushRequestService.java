package com.swd.ljdw.general.service.mq.remote.xiaomi.service;


import com.swd.ljdw.general.entity.dto.mq.push.xiaomi.XiaomiPushDTO;
import com.swd.ljdw.general.service.mq.remote.common.ResponseDTO;

/**
 * 小米推送服务
 */
public interface IXiaomiPushRequestService {
    /**
     * 下发消息
     */
    ResponseDTO pushMessage(XiaomiPushDTO pushDTO);
}
