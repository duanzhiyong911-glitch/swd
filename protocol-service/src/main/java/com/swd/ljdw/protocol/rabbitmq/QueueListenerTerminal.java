package com.swd.ljdw.protocol.rabbitmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.constant.CacheData;
import com.swd.ljdw.protocol.constant.MQCache;
import com.swd.ljdw.protocol.constant.MQConstant;
import com.swd.ljdw.protocol.constant.PlatformFlag;
import com.swd.ljdw.protocol.pojo.MqMsg;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Slf4j
@Service(QueueListenerTerminal.BEAN_NAME)
public class QueueListenerTerminal implements MessageListener {
	public static final String BEAN_NAME = "queueListenerTerminal";

	@Autowired
	private TerminalService terminalService;
	
	@Override
	public void onMessage(Message msg) {
		try {
			PlatformFlagContext.set(PlatformFlag.TO_C);
			String respMsg = new String(msg.getBody(), StandardCharsets.UTF_8);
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
				
			}else if(MQCache.MQ_MSGID_CAR_DEL == msgId){
				log.info("收到删除设备消息={}", respMsg);
				Terminal terminal = JSONObject.parseObject(mqMsg.getData().toString(), Terminal.class);
				terminalService.disconnectByImei(terminal.getImei());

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
