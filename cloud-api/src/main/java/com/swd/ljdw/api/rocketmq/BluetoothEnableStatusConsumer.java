package com.swd.ljdw.api.rocketmq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.api.helper.BluetoothHelper;
import com.swd.ljdw.commons.pojo.BluetoothEnableStatusDto;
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
public class BluetoothEnableStatusConsumer implements MessageListenerOrderly {

    @Autowired
    private BluetoothHelper bluetoothHelper;

    @Override
    public ConsumeOrderlyStatus consumeMessage(List<MessageExt> msgs, ConsumeOrderlyContext context) {
        try {
            List<BluetoothEnableStatusDto> bluetoothEnableStatusDtos = msgs.stream()
                    .map(v -> {
                        String body = new String(v.getBody(), StandardCharsets.UTF_8);
                        return JSON.parseObject(body, BluetoothEnableStatusDto.class);
                    }).collect(Collectors.toList());
            log.info("BluetoothEnableStatusConsumer收到消息，msgs: [{}]", JSON.toJSONString(bluetoothEnableStatusDtos));
            bluetoothEnableStatusDtos.forEach(v -> bluetoothHelper.updateEnableCache(v));
            return ConsumeOrderlyStatus.SUCCESS;
        } catch (Exception e) {
            log.error("BluetoothEnableStatusConsumer消费异常，msgs：[{}]，caused by", msgs, e);
            return ConsumeOrderlyStatus.SUCCESS;
        }
    }
}
