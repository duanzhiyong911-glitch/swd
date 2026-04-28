package com.swd.ljdw.protocol.protoTK.common;

import java.util.HashMap;
import java.util.Map;

public class PacketCmd {
	
	public static Map<String,Long> cmdIdMap=new HashMap<>();
	public static Map<String,Integer> serNoMap=new HashMap<>();
	
	static{
		serNoMap.put("001", 100);
		serNoMap.put("102", 102);
		serNoMap.put("104", 104);
		serNoMap.put("109", 109);
		serNoMap.put("509", 109);
		serNoMap.put("110", 110);
		serNoMap.put("111", 111);
		serNoMap.put("511", 111);
		serNoMap.put("112", 112);
		serNoMap.put("122", 122);
		serNoMap.put("124", 124);
		
		cmdIdMap.put("100", 100L);
		cmdIdMap.put("101", 100L);
		cmdIdMap.put("103", 100L);
	}
	
}
