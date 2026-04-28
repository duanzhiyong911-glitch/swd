package com.swd.ljdw.device.rocketmq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.pojo.BluetoothEnableStatusDto;
import com.swd.ljdw.device.helper.DeviceBluetoothHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.consumer.listener.ConsumeOrderlyContext;
import org.apache.rocketmq.client.consumer.listener.ConsumeOrderlyStatus;
import org.apache.rocketmq.client.consumer.listener.MessageListenerOrderly;
import org.apache.rocketmq.common.message.MessageExt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lrk
 * @date 2025/11/21
 */
@Slf4j
@Component
public class DeviceBluetoothEnableStatusConsumer implements MessageListenerOrderly {

    @Autowired
    private DeviceBluetoothHelper deviceBluetoothHelper;

    @Override
    public ConsumeOrderlyStatus consumeMessage(List<MessageExt> msgs, ConsumeOrderlyContext context) {
        try {
            List<BluetoothEnableStatusDto> bluetoothEnableStatusDtos = msgs.stream()
                    .map(v -> {
                        String body = new String(v.getBody(), StandardCharsets.UTF_8);
                        return JSON.parseObject(body, BluetoothEnableStatusDto.class);
                    }).collect(Collectors.toList());
            log.info("DeviceBluetoothEnableStatusConsumer收到消息，msgs: [{}]", JSON.toJSONString(bluetoothEnableStatusDtos));
            bluetoothEnableStatusDtos.forEach(v -> deviceBluetoothHelper.updateEnableCache(v));
            return ConsumeOrderlyStatus.SUCCESS;
        } catch (Exception e) {
            log.error("DeviceBluetoothEnableStatusConsumer消费异常，msgs：[{}]，caused by", msgs, e);
            return ConsumeOrderlyStatus.SUCCESS;
        }
    }
}
