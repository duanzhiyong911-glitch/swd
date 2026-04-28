package com.swd.ljdw.general.service.mq.remote.vivo.factory;


import com.swd.ljdw.general.entity.dto.mq.push.vivo.VivoPushDTO;
import com.swd.ljdw.general.service.mq.remote.common.RequestDTO;
import com.swd.ljdw.general.service.mq.remote.vivo.request.VivoMessagePushRequestDTO;

public interface VivoRequestFactory {

    /**
     * 下发消息
     */
    RequestDTO<VivoMessagePushRequestDTO> createPushMessageRequest(VivoPushDTO pushDTO);
}
