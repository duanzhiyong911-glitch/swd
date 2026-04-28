/**
 * 
 */
package com.swd.ljdw.protocol.protoJT794.entity.request;

import com.swd.ljdw.protocol.protoJT794.entity.PackageData;
import lombok.Data;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** 心跳数据包
 *  @author gsb
 *
 * @date 2020年3月16日
 */
@Data
public class StatusMsg {

		private Integer power;

	    private String imei;

	    private Set<Integer> alarmSet;

	    private Map<String, String> exDataMap;

	    private Set<Integer> statuSet;

	    private PackageData pkgData;

	    //工作模式，0x04:远程开关机模式
	    private Integer workMode;

	public StatusMsg() {
		this.alarmSet = new HashSet<Integer>();
		this.exDataMap = new HashMap<String, String>();
		this.statuSet = new HashSet<Integer>();
	}
}
