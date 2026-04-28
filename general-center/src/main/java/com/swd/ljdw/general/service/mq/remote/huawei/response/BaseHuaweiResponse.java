package com.swd.ljdw.general.service.mq.remote.huawei.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public abstract class BaseHuaweiResponse {
    private String code;
    private String msg;
    private String requestId;
}
