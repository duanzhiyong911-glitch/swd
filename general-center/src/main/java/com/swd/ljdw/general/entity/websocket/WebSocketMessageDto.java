package com.swd.ljdw.general.entity.websocket;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class WebSocketMessageDto implements Serializable {

    /**
     * 需要推送到的session key 列表
     */
    private List<Long> entIds;

    /**
     * 需要发送的消息
     */
    private Object message;
}
