package com.swd.ljdw.general.service.third.impl;

import com.swd.ljdw.commons.constant.MqConstant;
import com.swd.ljdw.general.service.mq.remote.oppo.callback.dto.OppoCallbackPushMessageDTO;
import com.swd.ljdw.general.service.third.OppoCallbackService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * OPPO回调服务实现类
 */
@Component
@Slf4j
public class OppoCallbackServiceImpl extends BaseCallbackServiceImpl<List<OppoCallbackPushMessageDTO>> implements OppoCallbackService<List<OppoCallbackPushMessageDTO>> {

    /**
     * 回调处理，做一个转发
     *
     * @param message
     */
    @Override
    public void dealCallback(List<OppoCallbackPushMessageDTO> message) {
        sendMessage(MqConstant.TOPIC_APP_PUSH_OPPO_ROUTING_KEY, message);
    }
}
