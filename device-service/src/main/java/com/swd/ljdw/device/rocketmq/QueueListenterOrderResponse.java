package com.swd.ljdw.device.rocketmq;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.feign.multimedia.RemoteVideoUploadService;
import com.swd.ljdw.api.pojo.alarm.AddUserMsgDto;
import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.constant.ControlTypeConstant;
import com.swd.ljdw.device.constant.RemoteControlConstant;
import com.swd.ljdw.device.constant.VoiceConstant;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.OrderLogDto;
import com.swd.ljdw.device.entity.dto.RemoteControl;
import com.swd.ljdw.device.entity.dto.mid.VoiceMessageDto;
import com.swd.ljdw.device.entity.po.OrderLog;
import com.swd.ljdw.device.entity.pojo.MqMsg;
import com.swd.ljdw.device.feign.UserMsgService;
import com.swd.ljdw.device.service.*;
import com.swd.ljdw.device.util.BeanUtil;
import com.swd.ljdw.device.util.RedisUtil;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Component
@RocketMQMessageListener(
		topic = RocketMQConstant.TOPIC_ORDER_RESPONSE,
		consumerGroup = RocketMQConstant.GROUP_ORDER_RESPONSE
)
public class QueueListenterOrderResponse implements RocketMQListener<MessageExt> {
	@Autowired 
	private OrderLogService orderLogService;
	@Autowired
	private UserMsgService userMsgService;
	@Autowired 
	private RemoteControlService remoteControlService;
	@Autowired
	private VoiceMessageService voiceMessageService;
	@Autowired
	private CarService carService;
	@Autowired
	private RedisService redisService;
	@Autowired
	private LabelLinkService labelLinkService;
	@Autowired
	private RemoteVideoUploadService remoteVideoUploadState;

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
			log.info("网关回复="+respMsg);
			
			/**判断消息类型*/
			JSONObject object=JSON.parseObject(respMsg);
			int msgId=object.getIntValue("msgId");
			if(MqMsgIdConstant.MQ_MSG_ID_CONTROL_DOWN_RSP==msgId){//网关下发终端，把终端的响应结果回复过来
				String serNo=object.getString("serNo");
				Integer controlRet=object.getJSONObject("data").getInteger("controlRet");
				String controlRespData=object.getJSONObject("data").getString("controlRspData");
//				Integer controlType=object.getJSONObject("data").getInteger("controlType");
				Integer downFlowId = object.getJSONObject("data").getInteger("downFlowId");
				
				//缓存数据
				RemoteControl remoteControlCache = remoteControlService.getCmdCache(serNo);
				MqMsg mqMsgCache = remoteControlService.getCmdMqMsgCache(serNo);
				Boolean isOrderBehaviorLog = false;
				RemoteControl remoteControl = null;
				if(remoteControlCache!=null) {
					log.info("网关回复 remoteControlCache:{}", JSON.toJSONString(remoteControlCache));
					remoteControl = remoteControlCache;
				}else {
					OrderLogDto orderLog = orderLogService.getBySerNO(serNo);
					if(ObjectUtil.isEmpty(orderLog)){
						orderLog = orderLogService.getBySerNOFromBehavior(serNo);
						if(ObjectUtil.isEmpty(orderLog)){
							isOrderBehaviorLog = true;
						}
					}
					log.info("网关回复 orderLog:{}", JSON.toJSONString(orderLog));
					remoteControl = new RemoteControl();
			    	remoteControl.setFkId(orderLog.getFkId());
			    	remoteControl.setFkIdType(orderLog.getFkIdType());
			    	remoteControl.setCarId(orderLog.getCarId());
			    	remoteControl.setControlType(Integer.parseInt(orderLog.getOrderType()));
					remoteControl.setImei(orderLog.getImei());
					String controlParam = object.getJSONObject("data").getString("controlParam");
					remoteControl.setParamName(controlParam);
					if (StringUtil.isBlank(controlParam)) {
						remoteControl.setParamName(orderLog.getOrderValue());
					}
				}
				
				// 更新视频云存储
				if (StringUtil.isNotBlank(remoteControl.getImei()) && downFlowId != null && serNo != null) {
					remoteVideoUploadState.updateVideoUploadState(remoteControl.getImei(), serNo, controlRet, downFlowId);
				}

				//若终端回复成功，则记录信息
				if(controlRet==RemoteControlConstant.REMOTE_CONTROL_TER_RESP_SUCC){
					int userMsgState = RemoteControlConstant.STATE_CONTROL_RESP_SUCC;
					AddUserMsgDto dto = new AddUserMsgDto();
					dto.setFkId(remoteControl.getFkId());
					dto.setFkIdType(remoteControl.getFkIdType());
					Long carId = remoteControl.getCarId();
					CarDto car = carService.getByCarId(carId);
					dto.setCarId(carId);
					dto.setMachineName(car.getMachineName());
					dto.setParamValue(remoteControl.getParamValue());
					dto.setSerNO(remoteControl.getSerNO());
					dto.setControlType(remoteControl.getControlType());
					dto.setState(userMsgState);
					log.info("网关回复 UserMsg:{}", JSON.toJSONString(dto));
					userMsgService.addUserMsg(dto);
					handleVoiceOrderRecord(remoteControl.getControlType(), serNo, userMsgState, remoteControl.getParamName());
					// 处理子标签事宜
					labelLinkService.handleLabelOrderRecord(remoteControl, controlRespData);

				}
				
				Integer state=RemoteControlConstant.STATE_CONTROL_RESP_SUCC;
				// 特殊处理驾驶行为回复“EDECELE=Fail!”、"EDECELE=Fail!"、"EANGLE=Fail!"代表成功
				boolean a = controlRespData.toUpperCase().contains("FAIL")
						||controlRespData.toUpperCase().contains("ERROR")
						||controlRespData.toUpperCase().contains("ERRO");
				boolean respDataFail = a
						&& !controlRespData.startsWith("EACCELE=Fail!")
						&& !controlRespData.startsWith("EDECELE=Fail!")
						&& !controlRespData.startsWith("EANGLE=Fail!");
				//REMOTE_CONTROL_TER_RESP_FAIL 终端回复失败；回复内容包含fail、error关键字的为失败
				if(controlRet!= RemoteControlConstant.REMOTE_CONTROL_TER_RESP_SUCC||respDataFail) {
					state=RemoteControlConstant.STATE_CONTROL_RESP_FAIL;
					controlRet = RemoteControlConstant.REMOTE_CONTROL_TER_RESP_FAIL;
					handleVoiceOrderRecord(remoteControl.getControlType(), serNo, state, remoteControl.getParamName());
				}
				// 通用应答如果回复内容是空，只要是成功，默认填充OK
				if (controlRet== RemoteControlConstant.REMOTE_CONTROL_TER_RESP_SUCC
						&& StringUtil.isBlank(controlRespData)){
					controlRespData = "OK";
				}
				//根据网关回复，更新数据库状态
				if(isOrderBehaviorLog){
					log.info("更新tOrderBehaviorLog");
					orderLogService.updateBehavior(serNo,state,controlRespData);
				}else {
					log.info("更新tOrderLog");
					orderLogService.update(serNo,state,controlRespData);
					// 录音指令执行成功，添加到缓存，用来判断录音状态
					if (Objects.equals(controlRet, RemoteControlConstant.REMOTE_CONTROL_TER_RESP_SUCC)
							&& Objects.equals(remoteControl.getControlType(), ControlTypeConstant.CONTROL_TYPE_VOICE)) {
						OrderLog orderLog = BeanUtil.copyToEntity(remoteControl, OrderLog.class);
						orderLog.setOrderType(String.valueOf(remoteControl.getControlType()));
						orderLog.setOrderValue(remoteControl.getParamName());
						orderLog.setResponse(remoteControl.getParamValue());
						orderLog.setState(RemoteControlConstant.STATE_CONTROL_RESP_SUCC);
						redisService.add(RedisConstant.ORDER_VOICE + orderLog.getCarId(), JSON.toJSONString(orderLog), 600);
					}
				}
				//根据网关回复，更新缓存状态
				if(remoteControlCache!=null) {
					remoteControlCache.setResCode(controlRet);
					remoteControlCache.setParamValue(controlRespData);
					remoteControlService.editCmdCache(serNo, remoteControlCache);
				}
				if(mqMsgCache!=null) {
					mqMsgCache.setState(state);
					remoteControlService.editCmdMqMsgCache(serNo, mqMsgCache);
				}
				String imei = remoteControl.getImei();
				Boolean isTr11 = checkMachineTypeTr11(imei);
				// tr11录音消息处理
				tr11VoiceMessageProcess(isTr11, serNo, state, imei);
			}else if(MqMsgIdConstant.MQ_MSG_ID_CONTROL_TER==msgId){//网关下发终端成功，终端未有回复结果的状态
				String serNo=object.getString("serNo");
				Integer controlRet=object.getJSONObject("data").getInteger("controlRet");
				Integer downFlowId = object.getJSONObject("data").getInteger("downFlowId");
				
				//网关状态转换为后端状态
				Integer state = null;
				//REMOTE_CONTROL_SEND_FAIL 设备离线下发失败
				//不更新状态 RemoteControlConstant.STATE_CONTROL_SEND_NO;
				if(controlRet==RemoteControlConstant.REMOTE_CONTROL_SEND_FAIL) {
					return;
				}
				
				if(controlRet==RemoteControlConstant.REMOTE_CONTROL_SEND_SUCC){
					state = RemoteControlConstant.STATE_CONTROL_SEND_SUCC;
				}else {
					//REMOTE_CONTROL_TER_NOTSUPPORT 未配置好不支持
					state = RemoteControlConstant.STATE_CONTROL_RESP_FAIL;
				}

				//根据网关回复，更新缓存状态
				RemoteControl remoteControlCache = remoteControlService.getCmdCache(serNo);
				MqMsg mqMsgCache = remoteControlService.getCmdMqMsgCache(serNo);
				
				// 更新视频云存储
				if (remoteControlCache != null && StringUtil.isNotBlank(remoteControlCache.getImei()) && downFlowId != null && serNo != null) {
					remoteVideoUploadState.updateVideoUploadState(remoteControlCache.getImei(), serNo, controlRet, downFlowId);
				}
				
				//根据网关回复，更新数据库状态
				orderLogService.updateState(serNo, state);

				if(remoteControlCache!=null) {
					remoteControlCache.setResCode(controlRet);
					remoteControlService.editCmdCache(serNo, remoteControlCache);
				}
				if(mqMsgCache!=null) {
					mqMsgCache.setState(state);
					remoteControlService.editCmdMqMsgCache(serNo, mqMsgCache);
				}
			}
			
		} catch (NumberFormatException e) {
			/*
			 * 忽略异常，openAPI接口缺少校验导致。
			 * https://alidocs.dingtalk.com/i/nodes/EpGBa2Lm8ajlGwgzHvEBEgmxWgN7R35y?utm_scene=team_space&iframeQuery=anchorId%3Duu_mipttifdy601gkmk28
			 */
			log.warn("指令回复MQ消费异常", e);
		} catch (Exception e) {
			log.error("指令回复MQ消费异常", e);
		}
	}
	
	/**
	 * 记录录音状态
	 * @author: saiuna
	 * @Date: 2020/11/30  14:48
	 */
	private void handleVoiceOrderRecord(Integer controlType, String serNO, Integer OrderState, String paramName) {
		if (StringUtil.isBlank(paramName) || !ControlTypeConstant.CONTROL_TYPE_VOICE.equals(controlType) ||
				OrderState == VoiceConstant.StateEnum.SEND_OUT.getCode()) {
			return;
		}

//		String name = RemoteControlMsg.getRemoteMsg("cn", paramName);
//		boolean isRecord = name == null ? false : (name.contains("录音") ? true : false);
//		if (!isRecord) {
//			return;
//		}

		try {
			//更新录音msgType为5的是否成功
			VoiceMessageDto reordResult = voiceMessageService.getVoiceRecordResultByMap(serNO);
			if (reordResult == null) {
				return;
			}
			//更新为执行结果 ，并且赋予指令的执行结果
			reordResult.setState(OrderState);
			reordResult.setUpdateTime(DateTimeUtil.getUTCNowTime());
			reordResult.setMsgType(VoiceConstant.ExpireMsgTypeEnum.EXECUT_RESULT.getCode());
			voiceMessageService.updateById(reordResult);

			if (reordResult.getVoiceType() == VoiceConstant.VoiceTypeEnum.CLOSE_RECORD.getCode()) {
				//unlock when  close record success
				if (OrderState == VoiceConstant.StateEnum.SUCCESS.getCode()) {
					voiceMessageService.unLockDevice(reordResult.getImei());
				} else {
					voiceMessageService.lockDevice(reordResult.getImei(), -1);
				}
			} else if (OrderState == VoiceConstant.StateEnum.FAIL.getCode() || OrderState == VoiceConstant.StateEnum.UNSEND.getCode()
					|| OrderState == VoiceConstant.StateEnum.EXPIRED.getCode() ) {
				//unlock when execute order fail,unsend or
				voiceMessageService.unLockDevice(reordResult.getImei());
			}
			log.info("更新录音指令成功,serNo为 {}, VoiceMessage = {}",  serNO, reordResult.toString());
		} catch (Exception e1) {
			log.error("更新录音指令下发消息异常,serNo为 + " + serNO + "{}",  e1);
		}

	}
	/**
	 * 检查是否是tr11型号设备
	 * @param imei
	 * @return
	 */
	private Boolean checkMachineTypeTr11(String imei) {
		String machinetype = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_TYPE);
		if (!StringUtil.isEmpty(machinetype)){
			String[] split = machinetype.split(",");
			Integer machineTypeId = Integer.valueOf(split[0]);
			return machineTypeId.equals(MachineTypeID.TR11);
		}
		return false;
	}

	/**
	 * tr11录音消息处理
	 * @param isTr11
	 * @param serNo
	 * @param state
	 * @param imei
	 */
	private void tr11VoiceMessageProcess(Boolean isTr11, String serNo, Integer state, String imei) {
		if (isTr11){
			int msgType = VoiceConstant.ExpireMsgTypeEnum.VOICE_FILE.getCode();
			voiceMessageService.updateVoiceMessageByMap(msgType,serNo,state);
			if (state.equals(RemoteControlConstant.STATE_CONTROL_RESP_SUCC)){
				log.info("TR11型号设备：{},指令序列号：{}， 更新录音消息状态为【执行成功】", imei, serNo);
			} else {
				voiceMessageService.unLockDevice(imei);
				log.info("TR11型号设备：{},指令序列号：{}， 更新录音消息状态为【执行失败】", imei, serNo);
			}
		}
	}

//	/**
//	 * 记录录音状态
//	 * @author: saiuna
//	 * @Date: 2020/11/30  14:48
//	 */
//	private void handleVoiceOrderRecord(Integer controlType, String serNO, Integer OrderState, String paramName) {
//		if (!(OrderState.equals(VoiceConstant.StateEnum.SUCCESS.getCode()) || OrderState.equals(VoiceConstant.StateEnum.FAIL.getCode()))
//				|| StringUtil.isBlank(paramName)) {
//			return;
//		}
//
//		String name = RemoteControlMsg.getRemoteMsg("cn", paramName);
//		boolean isRecord = name == null ? false : (name.contains("录音") ? true : false);
//
//		if (ControlTypeConstant.CONTROL_TYPE_VOICE.equals(controlType) || isRecord) {
//			//更新录音msgType为5的是否成功
//			Map<String, Object> map = new HashMap<>();
//			map.put("msgType", VoiceConstant.ExpireMsgTypeEnum.EXECUTE_ANSWER.getCode());
//			map.put("serNo", serNO);
//			try {
//				VoiceMessage reordResult = voiceMessageService.getVoiceReordResultByMap(map);
//				if (reordResult == null) {
//					return;
//				}
//				//更新为执行结果 ，并且赋予指令的执行结果
//				reordResult.setState(OrderState);
//				reordResult.setUpdateTime(DateTimeUtil.getUTCNowTime());
//				reordResult.setMsgType(VoiceConstant.ExpireMsgTypeEnum.EXECUT_RESULT.getCode());
//				voiceMessageService.updateById(reordResult);
//
//				//unlock when  close record success
//				if (reordResult.getVoiceType() == VoiceConstant.VoiceTypeEnum.CLOSE_RECORD.getCode()) {
//					if (OrderState == VoiceConstant.StateEnum.SUCCESS.getCode()) {
//						voiceMessageService.unLockDevice(reordResult.getImei());
//					}
//				} else if (OrderState == VoiceConstant.StateEnum.FAIL.getCode() || OrderState == VoiceConstant.StateEnum.UNSEND.getCode()) {
//					//unlock when auto/manual record fail or unsend
//					voiceMessageService.unLockDevice(reordResult.getImei());
//				}
//			} catch (Exception e1) {
//				LogUtil.error("更新录音指令下发消息异常,serNo为 + " + serNO + "{}",  e1);
//			}
//		}
//	}

}
