package com.swd.ljdw.general.service.mq.remote.service;


import java.net.Proxy;

public interface ApiClient<T extends ApiConfig> {
    /**
     * 设置调用时需要使用的代理服务器
     *
     * @param proxy
     */
    default void setProxy(Proxy proxy) {
        // 大多数厂商不用代理, 默认不实现
    }
}
