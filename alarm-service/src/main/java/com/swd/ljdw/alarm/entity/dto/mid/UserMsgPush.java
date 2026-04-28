package com.swd.ljdw.alarm.entity.dto.mid;

import com.swd.ljdw.alarm.entity.po.UserMsg;
import lombok.Data;
import lombok.ToString;

import java.util.Map;

/**
 * 指令发送结果推送
 */
@Data
@ToString
public class UserMsgPush extends UserMsg {
	private Integer pushMsgType;
	private Integer state;
	private Map<String, Object> extParamMap;
}
