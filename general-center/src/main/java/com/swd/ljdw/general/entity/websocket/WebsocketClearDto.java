package com.swd.ljdw.general.entity.websocket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WebsocketClearDto {

    /**
     * 组织ID
     */
    private Long entId;

    /**
     * 场景类型 1：告警未读消息场景
     */
    private Integer sceneType;

    /**
     * sessionId
     */
    private String sessionId;
}
