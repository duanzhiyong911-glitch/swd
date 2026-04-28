package com.swd.ljdw.protocol.pojo;

import lombok.Data;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**  
* <p>Description: </p>   
* @author xuejun  
* @date 2020年3月12日 下午5:18:58
*/  
@Data
public class TerminalStatus {
	/** imei */
	private String imei;
	
	private String iccid;
	
	private String status;
	
	private Set<Integer> alarmSet = new HashSet<>();
	
	private Map<String,String> exDataMap = new HashMap<>();

	private PositionLatitude positionLatitude;

	/**
	 * 运动状态 0静止 1运动
	 */
	private String movingStatus;

	/**
	 * 运动累计时间
	 */
	private String movingTime;
}
