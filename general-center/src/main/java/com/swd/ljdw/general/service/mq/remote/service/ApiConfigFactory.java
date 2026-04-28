package com.swd.ljdw.general.service.mq.remote.service;

public interface ApiConfigFactory {

    <T extends ApiConfig> T getApiConfig(String pushType);
}
