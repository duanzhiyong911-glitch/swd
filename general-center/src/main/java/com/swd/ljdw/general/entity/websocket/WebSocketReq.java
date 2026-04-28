package com.swd.ljdw.general.entity.websocket;

import lombok.Builder;
import lombok.Data;
import org.springframework.web.bind.annotation.RequestParam;

@Data
@Builder
public class WebSocketReq {


    private String token;

    /**
     * 场景类型 1：告警未读消息场景
     */
    private Integer sceneType;

    /**
     * carId
     */
    private Long carId;

}
