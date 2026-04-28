package com.swd.ljdw.general.service.mq.remote.service.impl;

import com.swd.ljdw.general.service.mq.remote.service.ApiConfig;
import com.swd.ljdw.general.service.mq.remote.service.ApiConfigFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ApiConfigFactoryImpl implements ApiConfigFactory {
    private final Map<String, ApiConfig> apiConfigs;

    @Autowired
    public ApiConfigFactoryImpl(List<ApiConfig> configs) {
        this.apiConfigs = configs.stream()
                .collect(Collectors.toMap(ApiConfig::getConfigType, Function.identity()));
    }

    public <T extends ApiConfig> T getApiConfig(String pushType) {
        return (T) apiConfigs.get(pushType);
    }
}
