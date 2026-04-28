package com.swd.ljdw.general.service.mq.remote.vivo.factory.impl;

import com.swd.ljdw.general.entity.dto.mq.push.vivo.VivoPushDTO;
import com.swd.ljdw.general.service.mq.remote.common.RequestDTO;
import com.swd.ljdw.general.service.mq.remote.vivo.factory.VivoRequestFactory;
import com.swd.ljdw.general.service.mq.remote.vivo.request.VivoMessagePushRequestDTO;
import org.springframework.stereotype.Service;

@Service
public class VivoRequestFactoryImpl implements VivoRequestFactory {

    private static final String PUSH_API_URI = "/message/send";

    @Override
    public RequestDTO<VivoMessagePushRequestDTO> createPushMessageRequest(VivoPushDTO pushDTO) {
        VivoMessagePushRequestDTO vivoMessagePushRequestDTO = new VivoMessagePushRequestDTO();
        vivoMessagePushRequestDTO.setTitle(pushDTO.getTitle());
        vivoMessagePushRequestDTO.setBody(pushDTO.getBody());
        vivoMessagePushRequestDTO.setClientId(pushDTO.getClientId());
        return new RequestDTO<>(PUSH_API_URI, pushDTO.getClientId(), pushDTO.getConfigName(), vivoMessagePushRequestDTO);
    }

}
