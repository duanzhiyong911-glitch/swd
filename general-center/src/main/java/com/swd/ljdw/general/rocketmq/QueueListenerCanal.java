package com.swd.ljdw.general.rocketmq;

import cn.hutool.json.JSONUtil;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.general.entity.dto.mq.CanalMsgDto;
import com.swd.ljdw.general.service.impl.CanalProducerFactory;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Description QueueListenerCanal
 * @Author wangyi
 * @Date 2025-01-23
 */
@Component
@Slf4j
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_CANAL_SERVER, consumerGroup = RocketMQConstant.GROUP_CANAL_SERVER)
public class QueueListenerCanal implements RocketMQListener<String> {
    
    @Autowired
    private CanalProducerFactory canalProducerFactory;
    
    @Override
    public void onMessage(String message) {
        log.info("收到canal消息={}", message);
        try {
            if (message == null) {
                return;
            }
            CanalMsgDto bean = JSONUtil.toBean(message, CanalMsgDto.class);
            if (bean.getIsDdl()) {
                log.debug("DDL语句不做处理");
                return;
            }
            canalProducerFactory.getCanalService(bean.getTable()).produceMsg(bean);
        } catch (Exception e) {
            log.error("canal消息处理失败" + e);
        }
    }
}
