package com.swd.ljdw.general.service.mq.remote.service.impl;

import com.swd.ljdw.general.service.RedisService;
import com.swd.ljdw.general.service.mq.remote.honor.config.HonorConfig;
import com.swd.ljdw.general.service.mq.remote.service.AccessTokenManager;
import com.swd.ljdw.general.service.mq.remote.vivo.request.VivoGetTokenResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class VivoAccessTokenManagerImpl extends BaseAccessTokenManagerImpl<VivoGetTokenResponse> implements AccessTokenManager<VivoGetTokenResponse> {

    private static final String REFRESH_OPERATION_ID = "REFRESH_ACCESS_TOKEN_VIVO_";

    @Autowired
    private RedisService redisService;

    @Autowired
    private HonorConfig honorConfig;

    @Override
    public VivoGetTokenResponse getToken(String configName) {
        return null; //不实现
    }

    @Override
    protected String setAndReturnAccessToken(VivoGetTokenResponse tokenResponse, String configName) {
        String accessToken1 = tokenResponse.getAuthToken();
        int expiresIn = 24 * 60 * 60;
        redisService.add(getTokenId(configName), accessToken1, expiresIn - 5); //提前5秒过期
        return accessToken1;
    }

    @Override
    protected String getTokenId(String configName) {
        return REFRESH_OPERATION_ID + configName;
    }
}
