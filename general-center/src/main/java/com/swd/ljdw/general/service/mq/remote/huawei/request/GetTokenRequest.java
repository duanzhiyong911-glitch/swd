package com.swd.ljdw.general.service.mq.remote.huawei.request;

import com.alibaba.fastjson.TypeReference;
import com.swd.ljdw.commons.enums.ContentTypeEnum;
import com.swd.ljdw.general.service.mq.remote.huawei.constant.HuaweiRequestConstant;
import com.swd.ljdw.general.service.mq.remote.huawei.response.GetTokenResponse;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

/**
 * 获取token请求
 * grant_type=client_credentials&client_id=<客户端ID>&client_secret=<客户端密钥>
 */
@Setter
@Getter
public class GetTokenRequest extends BaseHuaweiRequest<GetTokenResponse> {

    public GetTokenRequest(String grant_type, String client_id, String client_secret) {
        super(HuaweiRequestConstant.HUAWEI_OAUTH2_GET_TOKEN, ContentTypeEnum.APPLICATION_FORM_URLENCODED, new TypeReference<GetTokenResponse>() {
        });
        this.grant_type = grant_type;
        this.client_id = client_id;
        this.client_secret = client_secret;
    }

    /**
     * client_credentials,表示为客户端模式
     */
    private String grant_type;
    private String client_id;
    private String client_secret;

    @Override
    public Map<String, String> toFormParams() {
        Map<String, String> params = new HashMap<>();
        params.put("grant_type", this.grant_type);
        params.put("client_id", this.client_id);
        params.put("client_secret", this.client_secret);
        return params;
    }
}
