package com.swd.ljdw.general.service.mq.remote.xiaomi.factory;


import com.swd.ljdw.general.entity.dto.mq.push.xiaomi.XiaomiPushDTO;
import com.swd.ljdw.general.service.mq.remote.common.RequestDTO;
import com.swd.ljdw.general.service.mq.remote.xiaomi.request.XiaomiMessagePushRequestDTO;

public interface XiaomiRequestFactory {

    /**
     * 下发消息
     */
    RequestDTO<XiaomiMessagePushRequestDTO> createPushMessageRequest(XiaomiPushDTO pushDTO);
}
