package com.swd.ljdw.general.service.mq.remote.oppo.factory.impl;

import com.swd.ljdw.general.entity.dto.mq.push.oppo.OppoPushDTO;
import com.swd.ljdw.general.service.mq.remote.common.RequestDTO;
import com.swd.ljdw.general.service.mq.remote.oppo.factory.OppoRequestFactory;
import com.swd.ljdw.general.service.mq.remote.oppo.request.OppoMessagePushRequestDTO;
import org.springframework.stereotype.Service;

@Service
public class OppoRequestFactoryImpl implements OppoRequestFactory {

    private static final String PUSH_API_URI = "/server/v1/message/notification/unicast";

    @Override
    public RequestDTO<OppoMessagePushRequestDTO> createPushMessageRequest(OppoPushDTO pushDTO) {
        OppoMessagePushRequestDTO oppoMessagePushRequestDTO = new OppoMessagePushRequestDTO();
        oppoMessagePushRequestDTO.setTitle(pushDTO.getTitle());
        oppoMessagePushRequestDTO.setBody(pushDTO.getBody());
        oppoMessagePushRequestDTO.setClientId(pushDTO.getClientId());
        return new RequestDTO<>(PUSH_API_URI, pushDTO.getClientId(), pushDTO.getConfigName(), oppoMessagePushRequestDTO);
    }

}
