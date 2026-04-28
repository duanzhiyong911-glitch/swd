package com.swd.ljdw.general.service.third.impl;

import com.swd.ljdw.commons.constant.MqConstant;
import com.swd.ljdw.general.service.third.VivoCallbackService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * VIVO回调服务实现类
 */
@Service
@Slf4j
public class VivoCallbackServiceImpl extends BaseCallbackServiceImpl<String> implements VivoCallbackService<String> {

    /**
     * 回调处理，做一个转发
     *
     * @param message
     */
    @Override
    public void dealCallback(String message) {
        sendMessage(MqConstant.TOPIC_APP_PUSH_VIVO_ROUTING_KEY, message);
    }
}
