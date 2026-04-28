package com.swd.ljdw.general.service.mq.remote.oppo.factory;


import com.swd.ljdw.general.entity.dto.mq.push.oppo.OppoPushDTO;
import com.swd.ljdw.general.service.mq.remote.common.RequestDTO;
import com.swd.ljdw.general.service.mq.remote.oppo.request.OppoMessagePushRequestDTO;

public interface OppoRequestFactory {

    /**
     * 下发消息
     */
    RequestDTO<OppoMessagePushRequestDTO> createPushMessageRequest(OppoPushDTO pushDTO);
}
