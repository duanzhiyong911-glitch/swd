package com.swd.ljdw.device.rocketmq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.device.entity.pojo.DeviceTransferMsg;
import com.swd.ljdw.device.service.ToClientUserCarBoundService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_CLIENT_DEVICE_TRANSFER,
        consumerGroup = RocketMQConstant.GROUP_CLIENT_DEVICE_TRANSFER
)
public class QueueListenerDeviceTransfer implements RocketMQListener<MessageExt> {

    @Autowired
    private ToClientUserCarBoundService toClientUserCarBoundService;

    @Override
    public void onMessage(MessageExt messageExt) {
        String respMsg = Optional.ofNullable(messageExt)
                .map(MessageExt::getBody)
                .map(bodyByteArr -> new String(bodyByteArr, StandardCharsets.UTF_8))
                .orElse(StringUtils.EMPTY);
        log.info("设备服务商转移接收到消息:{}", respMsg);
        try {
            DeviceTransferMsg deviceTransferMsg = JSON.parseObject(respMsg, DeviceTransferMsg.class);
            Long targetServiceUserId = deviceTransferMsg.getTargetServiceUserId();
            List<Long> carIds = deviceTransferMsg.getCarIds();
            List<Long> carOldServiceUserIds = deviceTransferMsg.getCarOldServiceUserIds();
            for (int i = 0; i < carIds.size(); i++) {
                toClientUserCarBoundService.equipmentTransferUpdateServiceProvider(targetServiceUserId, carIds.get(i), carOldServiceUserIds.get(i));
            }
        } catch (Exception e) {
            log.error("设备服务商转移消费异常,消息:{" + respMsg + "}", e);
        }
    }

}
