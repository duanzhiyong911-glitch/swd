package com.swd.ljdw.general.service.third.impl;

import com.swd.ljdw.commons.constant.MqConstant;
import com.swd.ljdw.general.service.mq.remote.huawei.callback.dto.HuaweiCallbackPushMessageDTO;
import com.swd.ljdw.general.service.third.HuaweiCallbackService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 华为回调服务实现类
 */
@Service
@Slf4j
public class HuaweiCallbackServiceImpl extends BaseCallbackServiceImpl<HuaweiCallbackPushMessageDTO> implements HuaweiCallbackService<HuaweiCallbackPushMessageDTO> {

    /**
     * 华为回调处理，做一个转发
     *
     * @param message
     */
    @Override
    public void dealCallback(HuaweiCallbackPushMessageDTO message) {
        sendMessage(MqConstant.TOPIC_APP_PUSH_HUAWEI_ROUTING_KEY, message);
    }
}
