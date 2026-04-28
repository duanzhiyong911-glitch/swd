package com.swd.ljdw.protocol.rocketmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.constant.CacheData;
import com.swd.ljdw.protocol.constant.MQConstant;
import com.swd.ljdw.protocol.constant.PlatformFlag;
import com.swd.ljdw.protocol.pojo.MqMsg;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * topic、consumerGroup通过启动时指定
 */
@Slf4j
@Component
@RocketMQMessageListener(topic = "topic_order_issue_${protocol.instance-identifier}",
		consumerGroup = "group_order_issue_${protocol.instance-identifier}")
public class RocketMQListenerTerminal implements RocketMQListener<String> {

	@Autowired
	private TerminalService terminalService;
	
	@Override
	public void onMessage(String respMsg) {
		try {
			PlatformFlagContext.set(PlatformFlag.SAAS);
			MqMsg mqMsg = JSON.parseObject(respMsg,MqMsg.class);
			int msgId = mqMsg.getMsgId();
			if (MQConstant.MQ_MSG_ID_CONTROL_TER == msgId) {
				log.info("收到指令下发数据={}", respMsg);
				TerControl terControl = JSONObject.parseObject(mqMsg.getData().toString(), TerControl.class);
				MsgProcessServiceBase base = CacheData.PROTOCOL_MAP.get(terminalService.getProtocalName(terControl.getImei()));
				if(base==null) {
					log.error("设备协议未添加，终端信息{}", terControl);
					return;
				}
				base.processCmdDown(terControl,mqMsg);
				
			}else if(MQConstant.MQ_MSG_ID_OFFLINE_CMD_TER == msgId){
				log.info("收到离线指令缓存删除消息={}", respMsg);
				Terminal terminal = JSONObject.parseObject(mqMsg.getData().toString(), Terminal.class);
				terminalService.delOfflineCmdCacheByImei(terminal.getImei());
				
			}else if (MQConstant.MQ_MSG_ID_DELAY_OFFLINE_TER == msgId) {
				log.info("收到延迟离线的处理结果={}", respMsg);
				Terminal terminal = JSONObject.parseObject(mqMsg.getData().toString(), Terminal.class);
				terminalService.delSessionForDelayOffline(terminal.getImei());
				
			}else if(MQConstant.MQ_MSG_ID_GATEWAY_TRANSFER == msgId){
				log.info("收到网关转移消息={}", respMsg);
				Terminal terminal = JSONObject.parseObject(mqMsg.getData().toString(), Terminal.class);
				terminalService.gatewayTransferMsgProcess(terminal.getImei(), terminal.getGate());
				
			}
		} catch (Exception e) {
			log.error("MQ消费异常", e);
		} finally {
			PlatformFlagContext.reset();
		}
	}
	
}
