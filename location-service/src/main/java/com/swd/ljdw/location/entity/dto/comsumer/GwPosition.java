package com.swd.ljdw.location.entity.dto.comsumer;


import com.swd.ljdw.location.entity.dto.label.LabelPointHistoryDto;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**  
* <p>Description: </p>   
* @author xuejun  
* @date 2020年3月19日 下午2:31:48
*/
@Data
public class GwPosition implements Serializable{
	/**
	 * ehcache本地缓序列化到磁盘使用
	 */
	private static final long serialVersionUID = 1L;
	/** imei */
	private String imei;
	/** 最后交互时间 */
	private String dataDt;
	/** 定位时间 */
	private String pointDt;
	
	private String redisPointDt;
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
	/** 告警UTC时间 */
	private String alarmTime;
	/** 时间过滤通过的告警 */
	private String filterValidAlarm;
	
	/** 停止时间 */
	private Integer stopTime;
	/** 是否是停车点 */
	private Boolean isStop;
	/** 里程 */
	private Integer signalMile;

	private String statFlag;
	/** 扩展字段 */
	private String exData;
	/** 备注 */
	private String remark;

	private Boolean terStatusFlag;
	/** 定位时间小于最新的时间则为旧数据 */
	private Boolean oldDataFlag;
	
	private Boolean invalidDelayFlag;

    /** UTC */
	private String stopDt;
	
	private Set<Integer> alarmSet;

	private Map<String, String> exDataMap;

	private LBSInfo lbsInfo;

	/** 原始时间（该时间为解析后时间，不做任何时区处理，用于做自适应时区） */
	private String originalTime;

    private Integer runStatus;

	/**
	 * WIFI信息
	 */
	private List<WifiInfo> wifiInfoList=new ArrayList<>();

	private List<LabelPointHistoryDto> labelPointHistoryList;

	@Override
	public String toString() {
		return "Position [imei=" + imei + ", dataDt=" + dataDt + ", pointDt=" + pointDt + ", redisPointDt="
				+ redisPointDt + ", longTime=" + longTime + ", pointType=" + pointType + ", lon=" + lon + ", lat=" + lat
				+ ", altitude=" + altitude + ", speed=" + speed + ", dir=" + dir + ", status=" + status + ", alarm="
				+ alarm + ", alarmTime=" + alarmTime + ", filterValidAlarm=" + filterValidAlarm + ", stopTime="
				+ stopTime + ", isStop=" + isStop + ", signalMile=" + signalMile + ", statFlag=" + statFlag
				+ ", exData=" + exData + ", remark=" + remark + ", terStatusFlag=" + terStatusFlag + ", oldDataFlag="
				+ oldDataFlag + ", invalidDelayFlag=" + invalidDelayFlag + ", stopDt=" + stopDt + ", alarmSet="
				+ alarmSet + ", exDataMap=" + exDataMap + "]";
	}

}
