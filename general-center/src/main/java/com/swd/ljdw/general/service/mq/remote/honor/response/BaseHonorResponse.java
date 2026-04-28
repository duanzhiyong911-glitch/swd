package com.swd.ljdw.general.service.mq.remote.honor.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public abstract class BaseHonorResponse {
    private Integer code;
    private String message;
}
