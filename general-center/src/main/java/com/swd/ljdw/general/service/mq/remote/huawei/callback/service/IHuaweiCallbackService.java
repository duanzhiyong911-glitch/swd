package com.swd.ljdw.general.service.mq.remote.huawei.callback.service;


import com.swd.ljdw.general.service.mq.remote.huawei.callback.dto.HuaweiCallbackPushMessageDTO;

public interface IHuaweiCallbackService {
    void dealCallback(HuaweiCallbackPushMessageDTO message);
}
