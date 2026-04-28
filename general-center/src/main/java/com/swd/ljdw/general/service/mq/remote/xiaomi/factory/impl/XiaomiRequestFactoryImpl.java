package com.swd.ljdw.general.service.mq.remote.xiaomi.factory.impl;

import com.swd.ljdw.general.entity.dto.mq.push.xiaomi.XiaomiPushDTO;
import com.swd.ljdw.general.service.mq.remote.common.RequestDTO;
import com.swd.ljdw.general.service.mq.remote.xiaomi.factory.XiaomiRequestFactory;
import com.swd.ljdw.general.service.mq.remote.xiaomi.request.XiaomiMessagePushRequestDTO;
import org.springframework.stereotype.Service;

@Service
public class XiaomiRequestFactoryImpl implements XiaomiRequestFactory {

    private static final String PUSH_API_URI = "/v3/message/regid";

    @Override
    public RequestDTO<XiaomiMessagePushRequestDTO> createPushMessageRequest(XiaomiPushDTO pushDTO) {
        XiaomiMessagePushRequestDTO xiaomiMessagePushRequestDTO = new XiaomiMessagePushRequestDTO();
        xiaomiMessagePushRequestDTO.setTitle(pushDTO.getTitle());
        xiaomiMessagePushRequestDTO.setBody(pushDTO.getBody());
        xiaomiMessagePushRequestDTO.setClientId(pushDTO.getClientId());
        return new RequestDTO<>(PUSH_API_URI, pushDTO.getClientId(), pushDTO.getConfigName(), xiaomiMessagePushRequestDTO);
    }

}
