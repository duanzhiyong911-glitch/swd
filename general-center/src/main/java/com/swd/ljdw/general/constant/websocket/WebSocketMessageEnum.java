package com.swd.ljdw.general.constant.websocket;


public enum WebSocketMessageEnum {

    HEALTH_CHECK_PING("ping"),
    HEALTH_CHECK_PONG("pong"),
    CONNECT_SUCCESS("connect_success");

    private String code;


    WebSocketMessageEnum(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
