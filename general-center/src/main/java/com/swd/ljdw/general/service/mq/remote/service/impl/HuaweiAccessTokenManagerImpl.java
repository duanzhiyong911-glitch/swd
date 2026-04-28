package com.swd.ljdw.general.service.mq.remote.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.swd.ljdw.general.constant.ErrorCodeConstant;
import com.swd.ljdw.general.exception.ApiInvocationException;
import com.swd.ljdw.general.service.RedisService;
import com.swd.ljdw.general.service.mq.remote.huawei.config.HuaweiConfig;
import com.swd.ljdw.general.service.mq.remote.huawei.constant.HuaweiRequestConstant;
import com.swd.ljdw.general.service.mq.remote.huawei.response.GetTokenResponse;
import com.swd.ljdw.general.service.mq.remote.service.AccessTokenManager;
import com.swd.ljdw.general.util.HttpClientUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class HuaweiAccessTokenManagerImpl extends BaseAccessTokenManagerImpl<GetTokenResponse> implements AccessTokenManager<GetTokenResponse> {

    private static final String REFRESH_OPERATION_ID = "REFRESH_ACCESS_TOKEN_HUAWEI_";

    @Autowired
    private RedisService redisService;

    @Autowired
    private HuaweiConfig huaweiConfig;

    /**
     * 获取鉴权TOKEN
     * grant_type=client_credentials&client_id=<客户端ID>&client_secret=<客户端密钥>
     * 获取token请求是个例外，错误响应和其他接口不同，需要单独处理
     */
    @Override
    public GetTokenResponse getToken(String configName) {
        Map<String, String> params = new HashMap<>();
        params.put("grant_type", "client_credentials");
        params.put("client_id", huaweiConfig.getClients().get(configName).getClientId());
        params.put("client_secret", huaweiConfig.getClients().get(configName).getClientSecret());

        String response;
        try {
            response = HttpClientUtils.post(HuaweiRequestConstant.HUAWEI_OAUTH2_BASE_URL + HuaweiRequestConstant.HUAWEI_OAUTH2_GET_TOKEN, params);
        } catch (IOException e) {
            log.error("获取 ACCESS TOKEN 时出现异常: {}", e.getMessage(), e);
            throw new ApiInvocationException(ErrorCodeConstant.IO_ERROR, "调用API接口时候出现异常：" + e.getMessage());
        }

        GetTokenResponse resp = JSONObject.parseObject(response, new TypeReference<GetTokenResponse>() {
        });

        if (resp == null) {
            throw new ApiInvocationException(ErrorCodeConstant.IO_ERROR, "无法解析响应报文");
        }

        if (resp.getError() != null) {
            throw new ApiInvocationException(String.valueOf(resp.getError()), resp.getError_description(), String.valueOf(resp.getSub_error()), null);
        }

        return resp;
    }

    @Override
    public String getTokenId(String configName) {
        return REFRESH_OPERATION_ID + configName;
    }

    @Override
    protected String setAndReturnAccessToken(GetTokenResponse tokenResponse, String configName) {
        String accessToken1 = tokenResponse.getAccess_token();
        Integer expiresIn = tokenResponse.getExpires_in();
        redisService.add(getTokenId(configName), accessToken1, expiresIn - 5); //提前5秒过期
        return accessToken1;
    }
}
