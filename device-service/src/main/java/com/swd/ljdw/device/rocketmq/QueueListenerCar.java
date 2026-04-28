package com.swd.ljdw.device.rocketmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.device.entity.pojo.MqMsg;
import com.swd.ljdw.device.entity.pojo.Terminal;
import com.swd.ljdw.device.service.TerminalCacheService;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_CAR_CHANGE,
        consumerGroup = RocketMQConstant.GROUP_CAR_CHANGE
)
public class QueueListenerCar implements RocketMQListener<MessageExt> {

    @Autowired
    private TerminalCacheService terminalCacheService;

    @Override
    public void onMessage(MessageExt messageExt) {
        String respMsg = Optional.ofNullable(messageExt)
                .map(MessageExt::getBody)
                .map(bodyByteArr -> new String(bodyByteArr, StandardCharsets.UTF_8))
                .orElse("");
        try {
            if (StringUtil.isBlank(respMsg)) {
                return;
            }
            MqMsg mqMsg = JSON.parseObject(respMsg, MqMsg.class);
            int msgId = mqMsg.getMsgId();
            if (MqMsgIdConstant.MQ_MSG_ID_CAR_DEL == msgId) {
                // 本地缓存
//                log.info("收到删除设备消息={}", respMsg);
//                Terminal terminal = JSONObject.parseObject(mqMsg.getData().toString(), Terminal.class);
//                terminalCacheService.delCacheByImei(terminal.getImei());
            } else if (MqMsgIdConstant.MQ_MSG_ID_CAR_TRAN == msgId) {
                // 本地缓存
//                log.info("收到删除设备消息={}", respMsg);
//                JSONObject jo = JSONObject.parseObject(mqMsg.getData().toString());
//                List<String> imeis = JSONObject.parseArray(jo.getString("imeis"), String.class);
//				ehcacheService.removeBatchTreeCache(imeis);
            } else if (MqMsgIdConstant.MQ_MSG_ID_USER_TRAN == msgId) {
                // 本地缓存
//                log.info("收到用户转移消息={}", respMsg);
//				ehcacheService.clearTreeCache();
            } else if (MqMsgIdConstant.MQ_MSG_ID_ALARM_SWITCH_UPDATE == msgId) {
                log.info("收到告警开关修改消息={}", respMsg);
                Terminal terminal = JSONObject.parseObject(mqMsg.getData().toString(), Terminal.class);
                terminalCacheService.updateCarAlarmSwitch(terminal.getImei());
            } else if (MqMsgIdConstant.MQ_MSG_ID_OIL_CHANGE == msgId) {
                // 本地缓存
//                log.info("收到油量变更消息={}", respMsg);
//                JSONObject jo = JSONObject.parseObject(mqMsg.getData().toString());
//                String imei = jo.getString("imei");
//                CarOil carOil = JSONObject.parseObject(jo.getString("oil"), CarOil.class);
//                String isDelete = jo.getString("isDelete");//1标识删除
//                if (StringUtil.isNotBlank(isDelete) && "1".equals(isDelete)) {
//                    terminalCacheService.delCarOil(imei, carOil);
//                    return;
//                }
//                terminalCacheService.updateCarOil(imei, carOil);
            } else {
                log.debug("未知ID类型，内容为[{}]", respMsg);
            }
        } catch (Exception e) {
            log.error("数据{}，MQ消费异常{}", respMsg, e);
        }
    }

}
