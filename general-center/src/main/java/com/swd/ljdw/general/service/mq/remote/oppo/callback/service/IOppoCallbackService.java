package com.swd.ljdw.general.service.mq.remote.oppo.callback.service;


import com.swd.ljdw.general.service.mq.remote.oppo.callback.dto.OppoCallbackPushMessageDTO;

import java.util.List;

public interface IOppoCallbackService {
    void dealCallback(List<OppoCallbackPushMessageDTO> messages);
}
