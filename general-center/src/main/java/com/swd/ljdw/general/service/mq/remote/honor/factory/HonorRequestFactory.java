package com.swd.ljdw.general.service.mq.remote.honor.factory;


import com.swd.ljdw.general.entity.dto.mq.push.honor.HonorPushDTO;
import com.swd.ljdw.general.service.mq.remote.honor.request.HonorPushMessageRequest;

public interface HonorRequestFactory {

    /**
     * 下发消息
     */
    HonorPushMessageRequest createPushMessageRequest(HonorPushDTO pushDTO);
}
