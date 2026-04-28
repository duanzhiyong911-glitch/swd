package com.swd.ljdw.general.service.mq.remote.service.impl;

import com.swd.ljdw.general.service.mq.remote.service.ApiClient;
import com.swd.ljdw.general.service.mq.remote.service.ApiConfig;
import com.swd.ljdw.general.service.mq.remote.service.ApiConfigFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.concurrent.ConcurrentHashMap;

/**
 * API调用服务基类实现
 */
@Slf4j
public abstract class BaseRequestExecutingServiceImpl<T extends ApiConfig> {
    private final ConcurrentHashMap<String, ApiClient<T>> clients = new ConcurrentHashMap<>(16);

    @Autowired
    private ApiConfigFactory apiConfigFactory;

    protected ApiClient<T> getClient(String pushType, String configName) {
        String key = pushType + "_" + configName;

        // 获取配置
        T apiConfig = getApiConfig(pushType);

        ApiClient<T> client = clients.get(key);
//        if (client != null && client.isConfigChanged(apiConfig)) {
//            log.debug("ApiClient 发生变动已移除");
//            clients.remove(key);
//            client = null;
//        }
        if (client == null) {
            client = createClient(apiConfig, configName);
            clients.put(key, client);
        }
        return client;
    }

    private T getApiConfig(String pushType) {
        return apiConfigFactory.getApiConfig(pushType);
    }

    protected abstract ApiClient<T> createClient(T apiConfig, String configName);
}
