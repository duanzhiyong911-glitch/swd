//package com.swd.ljdw.location.rocketmq;
//
//import com.alibaba.fastjson.JSON;
//import com.swd.ljdw.location.entity.po.Position;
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
//import java.util.ArrayList;
//import java.util.List;
//
//
///**
// * @author admin
// */
//@Component
//@Slf4j
//public class BatchQueueListenerPositionInsertConsumer implements MessageListenerOrderly {
//
//    @Autowired
//    private PositionService positionService;
//
//    private static final long SUSPEND_CURRENT_QUEUE_TIME_MILLIS = 1000;
//
//   @Override
//   public ConsumeOrderlyStatus consumeMessage(List<MessageExt> messages, ConsumeOrderlyContext context) {
//       List<Position> positions = new ArrayList<>();
//       try {
//           for (MessageExt messageExt : messages) {
//               String respMsg = new String(messageExt.getBody(), StandardCharsets.UTF_8);
//               Position position = JSON.parseObject(respMsg, Position.class);
//               positions.add(position);
//           }
//           log.info("BatchQueueListenerPositionInsertConsumer consumeMessage：[{}]条", positions.size());
//           positionService.insertBatch(positions);
//       }catch (Exception e){
//           log.error("BatchQueueListenerPositionInsertConsumer error，MQ消费异常", e);
//           context.setSuspendCurrentQueueTimeMillis(SUSPEND_CURRENT_QUEUE_TIME_MILLIS);
//           return ConsumeOrderlyStatus.SUSPEND_CURRENT_QUEUE_A_MOMENT;
//       }
//       return ConsumeOrderlyStatus.SUCCESS;
//   }
//
//}
