package com.swd.ljdw.function.pack.rocketmq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.pojo.DelayFallbackVersionMsg;
import com.swd.ljdw.function.pack.entity.po.Version;
import com.swd.ljdw.function.pack.service.VersionService;
import com.swd.ljdw.function.pack.service.feign.CarService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author LSY
 * @since 2024/8/2
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_DELAY_FALLBACK_VERSION,
        consumerGroup = RocketMQConstant.GROUP_DELAY_FALLBACK_VERSION
)
public class QueueListenerDelayFallbackVersion implements RocketMQListener<DelayFallbackVersionMsg> {
    @Autowired
    private VersionService versionService;
    @Autowired
    private CarService carService;

    @Override
    public void onMessage(DelayFallbackVersionMsg message) {
        String msgStr = JSON.toJSONString(message);
        log.info("{} 接收到消息 {}", this.getClass().getSimpleName(), msgStr);
        Version version = versionService.getOnSaleFreeVersion();
        if (Objects.isNull(version)) {
            log.info("当前无免费版, 跳过版本回退逻辑 {}", msgStr);
            return;
        }
        carService.fallbackVersion(message.getCarIdList(), message.getDeliverTime(), version.getVersionId());
    }
}
