package com.swd.ljdw.general.service.third;

/**
 * 回执处理器
 * @param <T> 处理类型
 */
public interface VivoCallbackService<T> {
    void dealCallback(T message);
}
