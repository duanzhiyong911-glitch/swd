package com.swd.ljdw.general.service.mq.remote.service;

import java.util.function.Supplier;

/**
 * Token管理器
 */
public interface AccessTokenManager<T> {

    /**
     * 根据传入配置，远程调用获取accessToken
     * @param configName
     * @return
     */
    String getOrRefreshAccessToken(String configName);

    /**
     * 灵活一点获取accessToken
     * @param getTokenSupplier
     * @return
     */
    String getOrRefreshAccessToken(Supplier<T> getTokenSupplier, String configName);
}
