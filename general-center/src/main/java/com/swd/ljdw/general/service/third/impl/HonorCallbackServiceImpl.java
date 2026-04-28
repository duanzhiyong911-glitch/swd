package com.swd.ljdw.general.service.third.impl;

import com.swd.ljdw.commons.constant.MqConstant;
import com.swd.ljdw.general.service.mq.remote.honor.callback.dto.HonorCallbackPushMessageDTO;
import com.swd.ljdw.general.service.third.HonorCallbackService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 荣耀回调服务实现类
 */
@Service
@Slf4j
public class HonorCallbackServiceImpl extends BaseCallbackServiceImpl<HonorCallbackPushMessageDTO> implements HonorCallbackService<HonorCallbackPushMessageDTO> {

    /**
     * 荣耀回调处理，做一个转发
     *
     * @param message
     */
    @Override
    public void dealCallback(HonorCallbackPushMessageDTO message) {
        sendMessage(MqConstant.TOPIC_APP_PUSH_HONOR_ROUTING_KEY, message);
    }
}
