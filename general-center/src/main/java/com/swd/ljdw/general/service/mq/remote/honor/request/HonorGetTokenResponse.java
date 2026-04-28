package com.swd.ljdw.general.service.mq.remote.honor.request;

import com.swd.ljdw.general.service.mq.remote.honor.response.BaseHonorResponse;
import lombok.Getter;
import lombok.Setter;

/**
 * 获取token响应
 */
@Getter
@Setter
public class HonorGetTokenResponse extends BaseHonorResponse {
    private String access_token;
    private Integer expires_in;
    private String token_type;
    //错误消息
    private Integer sub_error;
    private String error_description;
    private Integer error;
}
