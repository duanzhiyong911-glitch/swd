package com.swd.ljdw.general.service.mq.remote.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;

import com.swd.ljdw.general.constant.ErrorCodeConstant;
import com.swd.ljdw.general.service.mq.remote.honor.config.HonorConfig;
import com.swd.ljdw.general.service.mq.remote.honor.constant.HonorRequestConstant;
import com.swd.ljdw.general.service.mq.remote.honor.request.HonorGetTokenResponse;
import com.swd.ljdw.general.service.mq.remote.service.AccessTokenManager;
import com.swd.ljdw.general.exception.ApiInvocationException;
import com.swd.ljdw.general.service.RedisService;
import com.swd.ljdw.general.util.HttpClientUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class HonorAccessTokenManagerImpl extends BaseAccessTokenManagerImpl<HonorGetTokenResponse> implements AccessTokenManager<HonorGetTokenResponse> {

    private static final String REFRESH_OPERATION_ID = "REFRESH_ACCESS_TOKEN_HONOR_";
    private static final String ACCESS_TOKEN_PREFIX = "Bearer ";

    @Autowired
    private RedisService redisService;

    @Autowired
    private HonorConfig honorConfig;

    /**
     * 获取鉴权TOKEN
     * grant_type=client_credentials&client_id=<客户端ID>&client_secret=<客户端密钥>
     * 获取token请求是个例外，错误响应和其他接口不同，需要单独处理
     */
    @Override
    public HonorGetTokenResponse getToken(String configName) {
        Map<String, String> params = new HashMap<>();
        params.put("grant_type", "client_credentials");
        params.put("client_id", honorConfig.getClients().get(configName).getClientId());
        params.put("client_secret", honorConfig.getClients().get(configName).getClientSecret());

        String response;
        try {
            response = HttpClientUtils.post(HonorRequestConstant.HONOR_OAUTH2_BASE_URL + HonorRequestConstant.HONOR_OAUTH2_GET_TOKEN, params);
        } catch (IOException e) {
            log.error("获取 ACCESS TOKEN 时出现异常: {}", e.getMessage(), e);
            throw new ApiInvocationException(ErrorCodeConstant.IO_ERROR, "调用API接口时候出现异常：" + e.getMessage());
        }

        HonorGetTokenResponse resp = JSONObject.parseObject(response, new TypeReference<HonorGetTokenResponse>() {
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
    protected String setAndReturnAccessToken(HonorGetTokenResponse tokenResponse, String configName) {
        String accessToken1 = tokenResponse.getAccess_token();
        accessToken1 = ACCESS_TOKEN_PREFIX + accessToken1;
        Integer expiresIn = tokenResponse.getExpires_in();
        redisService.add(getTokenId(configName), accessToken1, expiresIn - 5); //提前5秒过期
        return accessToken1;
    }

    @Override
    protected String getTokenId(String configName) {
        return REFRESH_OPERATION_ID + configName;
    }
}
