package com.swd.ljdw.location.entity.po;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

/**
 * 位置
 * @author Leon 
 * 2017年8月18日 下午6:58:55
 */
@Data
public class GenPosition {
	private Long carId;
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
	/** 经度 */
	private Double lonc;
	/** 纬度 */
	private Double latc;
	/** 海拔高度 */
	private Integer altitude;

	public Integer getSpeed() {
		if(speed==null){
			return 0;
		}
		return speed;
	}

	/** 速度 */
	private Integer speed;

	/** 方向 */
	private Integer dir;

	public Integer getDir() {
		if(speed==null){
			return 0;
		}
		return dir;
	}
	/** 状态 */
	private String status;
	/** 告警 */
	private String alarm;
	/** 停止时间 */
	private Integer stopTime;
	/** 是否是停车点 */
	private Boolean isStop=false;
	/** 里程 */
	private Integer signalMile;
	/** 累计里程 */
	private Integer mileage;
	/** 扩展字段 */
	private String exData;
	/** 备注 */
	private String remark;
	/** 上次最后交互时间 */
	private String OldDataDt;
	
	private String statFlag;

	private Boolean attachFlag;
	/** 时间过滤通过的告警 */
	private String filterValidAlarm;

	/** 告警UTC时间 */
	private String alarmTime;

	private Integer realStopTime;


	@Override
	public String toString() {
		return "Position [carId=" + carId + ", imei=" + imei + ", dataDt=" + dataDt + ", pointDt=" + pointDt
				+ ", pointType=" + pointType + ", lon=" + lon + ", lat=" + lat + ", lonc=" + lonc + ", latc=" + latc
				+ ", altitude=" + altitude + ", speed=" + speed + ", dir=" + dir + ", status=" + status + ", alarm="
				+ alarm + ", stopTime=" + stopTime + ", isStop=" + isStop + ", signalMile=" + signalMile + ", mileage="
				+ mileage + ", exData=" + exData + ", remark=" + remark + ", OldDataDt=" + OldDataDt + ", statFlag="
				+ statFlag + "]";
	}

	public  String toJsonString() {
		return JSONObject.toJSONString(this);
	}


}
