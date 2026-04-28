/**
 * 
 */
package com.swd.ljdw.protocol.protoGT06.entity.request;

import com.swd.ljdw.protocol.pojo.WifiInfo;
import com.swd.ljdw.protocol.protoGT06.entity.PackageData;

import java.util.*;

/**位置信息 （S06A、DWS02、S106、R31、R31L、R31L-6X协议，不用解析报警信息）
 *  @author gsb
 *
 * @date 2020年3月16日  
 */
public class LocationMsg {
	////////======GPS信息
	  /**日期*/
		private Long dateTime;
		/**卫星数量*/
		private Integer gpsCnt;
		/**纬度*/
		private Double lat;
		/**经度*/
		private Double  lon;
		/**速度 值范围是：0x00~0xFF 表示范围 0~255 km/h*/
		private Integer speed;
		/**方向*/
		private Integer direction;	
		/**定位状态*/
		private Boolean pointed;
	////////======GPS信息	
    ////////======LBS信息	
		/**mcc*/
		private Integer mcc;
		/**mnc*/
		private Integer mnc;
		/**lac*/
		private Integer lac;
		/**cellID*/
		private Integer cellid;
		/** 信号 */
		private Integer signal;
    ////////======LBS信息
   ////////======终端信息内容	
		private byte[] terInfo;
		/** 电压等级（0-6）*/
		private Integer power;
		/** gsm信号强度  0：无信号1：信号极弱2：信号较弱3：信号良好4：信号强*/
		private Integer gsmLevel;
		 /**流水号*/
		 private String serNo;
		 /**imei*/
		 private String imei;
		 /**终端报警信息*/
		 private Set<Integer> alarmTypes;
		 /**额外字段*/
		 private Map<String, String> exData;
		 /**状态字段*/
		 private Set<Integer> statuSet;
		 /**acc状态*/
		 private Boolean accState;
		 /**电阻值*/
		 private Integer resistance;
		 
		 private PackageData packageData;
		 private int machineTypdId;
		 private Integer pointType;
	////////======终端信息内容
	////////======终端信息内容

	////////======WIFI定位信息内容
		private int wifiCnt;
		/**wifi mac地址及强度最多为8个*/
		private List<WifiInfo> wifiInfoList = new ArrayList<>();
	////////======WIFI定位信息内容

	/** 里程 */
	private Integer signalMile;

		 public LocationMsg() {
			 this.alarmTypes = new HashSet<Integer>();
			 this.exData = new HashMap<String, String>();
			 this.statuSet = new HashSet<Integer>();
		 }
		 
		public Long getDateTime() {
			return dateTime;
		}
		public void setDateTime(Long dateTime) {
			this.dateTime = dateTime;
		}
		public Integer getGpsCnt() {
			return gpsCnt;
		}
		public void setGpsCnt(Integer gpsCnt) {
			this.gpsCnt = gpsCnt;
		}
		public Double getLat() {
			return lat;
		}
		public void setLat(Double lat) {
			this.lat = lat;
		}
		public Double getLon() {
			return lon;
		}
		public void setLon(Double lon) {
			this.lon = lon;
		}
		public Integer getSpeed() {
			return speed;
		}
		public void setSpeed(Integer speed) {
			this.speed = speed;
		}
		public Integer getDirection() {
			return direction;
		}
		public void setDirection(Integer direction) {
			this.direction = direction;
		}
		public Integer getMcc() {
			return mcc;
		}
		public void setMcc(Integer mcc) {
			this.mcc = mcc;
		}
		public Integer getMnc() {
			return mnc;
		}
		public void setMnc(Integer mnc) {
			this.mnc = mnc;
		}
		public Integer getLac() {
			return lac;
		}
		public void setLac(Integer lac) {
			this.lac = lac;
		}
		public Integer getCellid() {
			return cellid;
		}
		public void setCellid(Integer cellid) {
			this.cellid = cellid;
		}
		public byte[] getTerInfo() {
			return terInfo;
		}
		public void setTerInfo(byte[] terInfo) {
			this.terInfo = terInfo;
		}
		public Integer getPower() {
			return power;
		}
		public void setPower(Integer power) {
			this.power = power;
		}
		public Integer getGsmLevel() {
			return gsmLevel;
		}
		public void setGsmLevel(Integer gsmLevel) {
			this.gsmLevel = gsmLevel;
		}
		public String getSerNo() {
			return serNo;
		}
		public void setSerNo(String serNo) {
			this.serNo = serNo;
		}
		
		public Set<Integer> getAlarmTypes() {
			return alarmTypes;
		}
		public void setAlarmTypes(Set<Integer> alarmTypes) {
			this.alarmTypes = alarmTypes;
		}
		
		public Map<String, String> getExData() {
			return exData;
		}
		public void setExData(Map<String, String> exData) {
			this.exData = exData;
		}

		public PackageData getPackageData() {
			return packageData;
		}
		public void setPackageData(PackageData packageData) {
			this.packageData = packageData;
		}
		public String getImei() {
			return imei;
		}
		public void setImei(String imei) {
			this.imei = imei;
		}
		
		public Boolean getPointed() {
			return pointed;
		}
		public void setPointed(Boolean pointed) {
			this.pointed = pointed;
		}
		public Boolean getAccState() {
			return accState;
		}
		public void setAccState(Boolean accState) {
			this.accState = accState;
		}
		public Set<Integer> getStatuSet() {
			return statuSet;
		}
		public void setStatuSet(Set<Integer> statuSet) {
			this.statuSet = statuSet;
		}
		public Integer getResistance() {
			return resistance;
		}

		public void setResistance(Integer resistance) {
			this.resistance = resistance;
		}
		
		public int getMachineTypdId() {
			return machineTypdId;
		}

		public void setMachineTypdId(int machineTypdId) {
			this.machineTypdId = machineTypdId;
		}

	public Integer getPointType() {
		return pointType;
	}

	public void setPointType(Integer pointType) {
		this.pointType = pointType;
	}

		public int getWifiCnt() {
			return wifiCnt;
		}

		public void setWifiCnt(int wifiCnt) {
			this.wifiCnt = wifiCnt;
		}

	public List<WifiInfo> getWifiInfoList() {
		return wifiInfoList;
	}

	public void setWifiInfoList(List<WifiInfo> wifiInfoList) {
		this.wifiInfoList = wifiInfoList;
	}

	public Integer getSignalMile() {
		return signalMile;
	}

	public void setSignalMile(Integer signalMile) {
		this.signalMile = signalMile;
	}

	public Integer getSignal() {
		return signal;
	}

	public void setSignal(Integer signal) {
		this.signal = signal;
	}

	@Override
		public String toString() {
			return "LocationMsg [dateTime=" + dateTime + ", gpsCnt=" + gpsCnt + ", lat=" + lat + ", lon=" + lon
					+ ", speed=" + speed + ", direction=" + direction + ", pointed=" + pointed + ", mcc=" + mcc
					+ ", mnc=" + mnc + ", lac=" + lac + ", cellid=" + cellid + ", terInfo=" + Arrays.toString(terInfo)
					+ ", power=" + power + ", gsmLevel=" + gsmLevel + ", serNo=" + serNo + ", imei=" + imei
					+ ", alarmTypes=" + alarmTypes + ", exData=" + exData + ", statuSet=" + statuSet + ", accState="
					+ accState + ", resistance=" + resistance + ", packageData=" + packageData + ", machineTypdId="
					+ machineTypdId + ", signalMile=" + signalMile + "]";
		}

		
        
}
