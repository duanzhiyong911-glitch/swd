package com.swd.ljdw.general.service.mq.remote.xiaomi.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public abstract class BaseXiaomiResponse {
    private String code;
    private String msg;
    private String requestId;
}
