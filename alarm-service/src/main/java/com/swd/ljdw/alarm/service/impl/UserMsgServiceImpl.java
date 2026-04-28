package com.swd.ljdw.alarm.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.alarm.constant.RemoteControlConstant;
import com.swd.ljdw.alarm.entity.dto.mid.UserMsgPush;
import com.swd.ljdw.alarm.entity.po.UserMsg;
import com.swd.ljdw.alarm.mapper.core.UserMsgMapper;
import com.swd.ljdw.alarm.service.MQProducer;
import com.swd.ljdw.alarm.service.UserMsgService;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import com.swd.ljdw.alarm.util.StringUtil;
import com.swd.ljdw.api.pojo.alarm.AddUserMsgDto;
import com.swd.ljdw.commons.constant.MsgPushParamConstant;
import com.swd.ljdw.commons.constant.MsgPushTypeConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service("userMsgService")
public class UserMsgServiceImpl implements UserMsgService {
	@Autowired 
    private UserMsgMapper userMsgMapper;
	@Autowired
	private MQProducer mqProducer;

	@Override
	public void insert(UserMsg userMsg) {
		userMsgMapper.insert(userMsg);
	}

	@Override
	public void updateRead(String alarmId) {
		userMsgMapper.updateRead(alarmId);
	}

	@Override
	public void updateAllRead(Integer fkIdType, Long fkId) {
		Map<String,Object> params=new HashMap<String,Object>();
		params.put("fkIdType", fkIdType);
		params.put("fkId", fkId);
		
		userMsgMapper.updateAllRead(params);
	}

	@Override
	public Integer getNotReadByUserPageCount(Integer fkIdType, Long fkId,Integer msgType) {
		Map<String,Object> params=new HashMap<String,Object>();
		params.put("fkIdType", fkIdType);
		params.put("fkId", fkId);
		params.put("msgType", msgType);
		
		return userMsgMapper.getNotReadByUserPageCount(params);
	}

	@Override
	public List<UserMsg> getNotReadByUserPage(Integer fkIdType, Long fkId,Integer msgType, Integer rowCount, Integer pageNO) {
		Map<String,Object> params=new HashMap<String,Object>();
		params.put("fkIdType", fkIdType);
		params.put("fkId", fkId);
		params.put("msgType", msgType);
		params.put("rowCount", rowCount);
		params.put("rowIndex", rowCount*(pageNO-1));
		
		return userMsgMapper.getNotReadByUserPage(params);
	}

	@Override
	public void delOldMsg(Integer fkIdType, Long fkId,Long carId, Integer msgType) {
		Map<String,Object> params=new HashMap<String,Object>();
		params.put("fkIdType", fkIdType);
		params.put("fkId", fkId);
		params.put("carId", carId);
		params.put("msgType", msgType);
		
		userMsgMapper.delOldMsg(params);
	}
	
	@Override
	public UserMsg getUserCarMsg(Integer fkIdType, Long fkId,Long carId, Integer msgType) {
		Map<String,Object> params=new HashMap<String,Object>();
		params.put("fkIdType", fkIdType);
		params.put("fkId", fkId);
		params.put("carId", carId);
		params.put("msgType", msgType);
		
		return userMsgMapper.getUserCarMsg(params);
	}
	
	@Override
	public UserMsg getNew(Integer fkIdType, Long fkId, Integer msgType) {
		Map<String,Object> params=new HashMap<String,Object>();
		params.put("fkIdType", fkIdType);
		params.put("fkId", fkId);
		params.put("msgType", msgType);
		return userMsgMapper.getNew(params);
	}

	@Override
	public UserMsg getTop1UnRead(Map<String, Object> map) {
		return userMsgMapper.getTop1UnRead(map);
	}

	@Override
	public void addUserMsg(AddUserMsgDto addUserMsgDto) {

		if (Objects.isNull(addUserMsgDto.getFkId())) {
			log.warn("addUserMsg fkId is null,dto={}", JSONObject.toJSONString(addUserMsgDto));
			return;
		}
		Integer msgType=1;
		/**删除旧的消息*/
		delOldMsg(addUserMsgDto.getFkIdType(), addUserMsgDto.getFkId(),addUserMsgDto.getCarId(), msgType);
		/**添加新的消息*/
		UserMsg userMsg=new UserMsg();
		userMsg.setMsgId(StringUtil.getUUID());
		userMsg.setFkIdType(addUserMsgDto.getFkIdType());
		userMsg.setFkId(addUserMsgDto.getFkId());
		userMsg.setCarId(addUserMsgDto.getCarId());
		userMsg.setMachineName(addUserMsgDto.getMachineName());
		userMsg.setTitle(Objects.toString(addUserMsgDto.getControlType()));
		userMsg.setContent(Objects.toString(addUserMsgDto.getParamValue(), StringUtils.EMPTY));
		userMsg.setMsgTime(DateTimeUtil.getUTCNowTime());
		userMsg.setMsgType(msgType);
		userMsg.setExtData("serNO="+addUserMsgDto.getSerNO());
		userMsg.setRemark("state="+addUserMsgDto.getState());
		insert(userMsg);
		// 普通指令消息需要透传serNO给到APP，防盗拾音需要透传carId
		Integer pushMsgType = MsgPushTypeConstant.COMMAND_MESSAGE_PUSH;
		Map<String, Object> extParamMap = new HashMap<>();
		if(addUserMsgDto.getControlType()==3&&addUserMsgDto.getState()== RemoteControlConstant.STATE_CONTROL_RESP_SUCC){
			pushMsgType = MsgPushTypeConstant.RECORDING_MESSAGE_PUSH;
			extParamMap.put(MsgPushParamConstant.PARAM_A, addUserMsgDto.getCarId());
		} else {
			extParamMap.put(MsgPushParamConstant.PARAM_A, addUserMsgDto.getSerNO());
		}
		UserMsgPush userMsgPush = new UserMsgPush();
		BeanUtils.copyProperties(userMsg, userMsgPush);
		userMsgPush.setState(addUserMsgDto.getState());
		userMsgPush.setPushMsgType(pushMsgType);
		userMsgPush.setExtParamMap(extParamMap);
		mqProducer.sendAppPushOrderResp(JSONObject.toJSONString(userMsgPush));
	}

	@Override
	public UserMsg getTop1UnReadByParam(Integer fkIdType, Long fkId, Integer msgType) {
		Map<String, Object> map = new HashMap<>();
		map.put("fkIdType", fkIdType);
		map.put("fkId", fkId);
		map.put("msgType", msgType);
		return getTop1UnRead(map);
	}
}