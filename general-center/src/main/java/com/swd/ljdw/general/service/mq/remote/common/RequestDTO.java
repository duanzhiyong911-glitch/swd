package com.swd.ljdw.general.service.mq.remote.common;

import lombok.Data;

/**
 * 请求报文封装DTO
 * @param <T> 报文类型
 */
@Data
public class RequestDTO<T> {
    private String apiUri;
    private String clientId;
    private String configName;
    private T payload;

    public RequestDTO(String apiUri, String clientId, String configName, T payload) {
        this.apiUri = apiUri;
        this.clientId = clientId;
        this.configName = configName;
        this.payload = payload;
    }
}
