package com.swd.ljdw.general.service.mq.remote.huawei.service;


import com.swd.ljdw.general.entity.dto.mq.push.huawei.HuaweiPushDTO;
import com.swd.ljdw.general.service.mq.remote.huawei.response.BaseHuaweiResponse;

/**
 * 华为推送服务
 */
public interface IHuaweiPushRequestService {
    /**
     * 下发消息
     */
    BaseHuaweiResponse pushMessage(HuaweiPushDTO pushDTO);
}
