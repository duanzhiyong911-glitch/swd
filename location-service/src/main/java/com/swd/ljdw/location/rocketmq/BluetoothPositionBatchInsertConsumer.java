//package com.swd.ljdw.location.rocketmq;
//
//import com.alibaba.fastjson.JSON;
//import com.swd.ljdw.commons.pojo.BluetoothPosition;
//import com.swd.ljdw.location.service.PositionService;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.rocketmq.client.consumer.listener.ConsumeOrderlyContext;
//import org.apache.rocketmq.client.consumer.listener.ConsumeOrderlyStatus;
//import org.apache.rocketmq.client.consumer.listener.MessageListenerOrderly;
//import org.apache.rocketmq.common.message.MessageExt;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import java.nio.charset.StandardCharsets;
//import java.util.List;
//import java.util.stream.Collectors;
//
///**
// * 蓝牙点位入库消费
// *
// * @author lrk
// * @date 2025/8/29
// */
//@Slf4j
//@Component
//public class BluetoothPositionBatchInsertConsumer implements MessageListenerOrderly {
//
//    @Autowired
//    private PositionService positionService;
//
//    private static final long SUSPEND_CURRENT_QUEUE_TIME_MILLIS = 1000;
//
//    @Override
//    public ConsumeOrderlyStatus consumeMessage(List<MessageExt> messages, ConsumeOrderlyContext context) {
//        try {
//            List<BluetoothPosition> positions = messages.stream()
//                    .map(message -> {
//                        String respMsg = new String(message.getBody(), StandardCharsets.UTF_8);
//                        return JSON.parseObject(respMsg, BluetoothPosition.class);
//                    })
//                    .collect(Collectors.toList());
//            log.info("bluetoothPositionBatchInsertConsumer consumeMessage：[{}]条", positions.size());
//            positionService.insertBluetoothBatch(positions);
//        } catch (Exception e) {
//            log.error("bluetoothPositionBatchInsertConsumer error，MQ消费异常", e);
//            context.setSuspendCurrentQueueTimeMillis(SUSPEND_CURRENT_QUEUE_TIME_MILLIS);
//            return ConsumeOrderlyStatus.SUSPEND_CURRENT_QUEUE_A_MOMENT;
//        }
//        return ConsumeOrderlyStatus.SUCCESS;
//    }
//
//}
