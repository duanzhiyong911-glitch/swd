/**
 * 
 */
package com.swd.ljdw.protocol.protoJT794.common;

import java.util.HashMap;
import java.util.Map;

/**
 *  @author gsb
 *
 * @date 2020年7月23日  
 */
public class ParamConstant {
	
	
	public static Map<Integer, String> params = new HashMap<Integer, String>();
	static {
		params.put(0x00000001, "Regular reporting interval");
		params.put(0x00000010, "APN");		
		params.put(0x00000029, "Real-time reporting interval");
		params.put(0xFFFF0002, "Alarm clock");
		params.put(0xFFFF0004, "Locate mode");
		params.put(0xFFFF0019, "Dismantling alarm");
		params.put(0xFFFF001A, "AGPS");
	}
	
	public static Map<Integer, String> locateMode = new HashMap<Integer, String>();
	static {
		locateMode.put(0, "GPS>WIFI>LBS");
		locateMode.put(1, "WIFI>LBS,GPS COLSE");
		locateMode.put(2, "COLSE");
		locateMode.put(3, "WIFI>LBS>GPS");		
	}

	
	public static void main(String[] args) {
		System.out.println(ParamConstant.params.get(0x00000001));
	}
}
