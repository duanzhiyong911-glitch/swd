package com.swd.ljdw.general.service.mq.remote.huawei.factory;


import com.swd.ljdw.general.entity.dto.mq.push.huawei.HuaweiPushDTO;
import com.swd.ljdw.general.service.mq.remote.huawei.request.PushMessageRequest;

public interface HuaweiRequestFactory {

    /**
     * 下发消息
     */
    PushMessageRequest createPushMessageRequest(HuaweiPushDTO pushDTO);
}
