package com.swd.ljdw.general.service.mq.remote.honor.callback.service;


import com.swd.ljdw.general.service.mq.remote.honor.callback.dto.HonorCallbackPushMessageDTO;

public interface IHonorCallbackService {
    void dealCallback(HonorCallbackPushMessageDTO message);
}
