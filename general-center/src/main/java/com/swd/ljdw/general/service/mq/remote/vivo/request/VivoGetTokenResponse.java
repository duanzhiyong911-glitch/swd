package com.swd.ljdw.general.service.mq.remote.vivo.request;

import lombok.Getter;
import lombok.Setter;

/**
 * 获取token响应
 * vivo的自己封装的response，就简单写点必要属性就好了
 */
@Getter
@Setter
public class VivoGetTokenResponse {
    private String authToken;
}
