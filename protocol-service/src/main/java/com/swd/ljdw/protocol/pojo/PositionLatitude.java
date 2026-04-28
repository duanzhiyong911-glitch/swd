package com.swd.ljdw.protocol.pojo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>Description: </p>
 * @author xuejun
 * @date 2020年3月19日 下午2:31:48
 */
@Data
public class PositionLatitude {
	/** imei */
	private String imei;
	/** 经度 */
	private Double lon;
	/** 纬度 */
	private Double lat;

	private Long longTime;

	/**
	 * LBS信息
	 */
	private LbsInfo lbsInfo;

		/**
	 * WIFI信息
	 */
	private List<WifiInfo> wifiInfoList = new ArrayList<>();

	private Integer calculateType;
}
