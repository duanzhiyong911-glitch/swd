package com.swd.ljdw.protocol.constant;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.pojo.Multimedia;
import com.swd.ljdw.protocol.pojo.Picture;
import com.swd.ljdw.protocol.pojo.VideoList;
import com.swd.ljdw.protocol.pojo.Voice;

public class CacheData {

	public static Map<String,Voice> voiceCache = new HashMap<>();

	/**
	 * 是否是空包标识 0为空包，1为声音包
	 */
	public static Map<String,Integer> voiceIdentification = new HashMap<>();

	public static Map<String, Picture> pictureCache = new HashMap<>();
	
	public static Map<String,MsgProcessServiceBase> PROTOCOL_MAP = new ConcurrentHashMap<>();

	public static Map<String, Multimedia> multimediaCache = new HashMap<>();

	public static Map<String, VideoList> videoListCache = new HashMap<>();

	public static Map<String, List<byte[]>> multiLocationCache = new HashMap<>();

}
