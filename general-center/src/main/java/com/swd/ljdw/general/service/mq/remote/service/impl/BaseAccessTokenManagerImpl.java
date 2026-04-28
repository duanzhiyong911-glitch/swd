package com.swd.ljdw.general.service.mq.remote.service.impl;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.general.exception.OperationFailedException;
import com.swd.ljdw.general.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.function.Supplier;

@Slf4j
public abstract class BaseAccessTokenManagerImpl<T> {

    @Autowired
    private RedisService redisService;

    /**
     * 获取accessToken
     * 调用该接口需要实现getToken和setAndReturnAccessToken
     * @param configName
     * @return
     */
    public String getOrRefreshAccessToken(String configName) {
        String accessToken = getAccessToken(configName);
        if (accessToken != null) return accessToken;

        // 获取accessToken
        T tokenResponse;
        try {
            tokenResponse = getToken(configName);
            return setAndReturnAccessToken(tokenResponse, configName);
        } catch (Exception e) {
            throw new OperationFailedException("刷新 ACCESS TOKEN 时出现错误: " + e.getMessage(), e);
        }
    }

    public String getOrRefreshAccessToken(Supplier<T> getTokenSupplier, String configName) {
        String accessToken = getAccessToken(configName);
        if (accessToken != null) return accessToken;

        // 获取accessToken
        T tokenResponse;
        try {
            tokenResponse = getTokenSupplier.get();
            log.info("ACCESS TOKEN 获取成功: {}", JSON.toJSONString(tokenResponse));
            return setAndReturnAccessToken(tokenResponse, configName);
        } catch (Exception e) {
            throw new OperationFailedException("刷新 ACCESS TOKEN 时出现错误: " + e.getMessage(), e);
        }
    }

    private @Nullable String getAccessToken(String configName) {
        String accessToken = redisService.get(getTokenId(configName));
        if (accessToken != null && !accessToken.isEmpty()) {
            return accessToken;
        }
        return null;
    }

    protected abstract String setAndReturnAccessToken(T tokenResponse, String configName);

    protected abstract T getToken(String configName);

    protected abstract String getTokenId(String configName);
}
