package com.swd.ljdw.protocol.pojo;

import com.swd.ljdw.protocol.constant.PacketShare;
import lombok.Data;
import org.springframework.util.StringUtils;

import java.util.*;

/**  
* <p>Description: </p>   
* @author xuejun  
* @date 2020年3月19日 下午2:31:48
*/  
@Data
public class Position {
	/** imei */
	private String imei;
	/** 最后交互时间 */
	private String dataDt;
	/** 定位时间 */
	private String pointDt;
	/** UTC毫秒 */
	private Long longTime;
	/** 定位方式 */
	private Integer pointType;
	/** 经度 */
	private Double lon;
	/** 纬度 */
	private Double lat;
	/** 海拔高度 */
	private Integer altitude;
	/** 速度 */
	private Integer speed;
	/** 方向 */
	private Integer dir;
	/** 状态 */
	private String status;
	/** 告警 */
	private String alarm;
	/** 停止时间 */
	private Integer stopTime;
	/** 是否是停车点 */
	private Boolean isStop;
	/** 里程 */
	private Integer signalMile;
	/** 是否定位*/
	private Boolean isPointed;

	private String statFlag;

	private Set<Integer> alarmSet = new HashSet<>();

	private Map<String, String> exDataMap = new HashMap<>();

	/**
	 * LBS信息
	 */
	private LbsInfo lbsInfo;

	/**
	 * WIFI信息
	 */
	private List<WifiInfo> wifiInfoList = new ArrayList<>();

	/** 蓝牙信息 */
	private List<BluetoothInfo> bluetoothInfoList = new ArrayList<>();

	/** 扩展字段 */
	private String exData;

	private Integer priority;

	private Integer satellites;

	private Integer event;

	private Map<String, Object> attributes;

	private PositionLatitude positionLatitude;

	private Integer calculateType;

	/** 原始时间（该时间为解析后时间，不做任何时区处理，用于coumser做自适应时区） */
	private String originalTime;


	/**
	 * 居家状态
	 */
	public Integer homeStatus;

	public void addStatus(String newStatus) {
		this.status = StringUtils.isEmpty(this.status)
				? newStatus
				: this.status + PacketShare.COLON + newStatus;
	}


}
