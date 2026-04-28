package com.swd.ljdw.device.constant;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

@Slf4j
public class OneNetConstant {

	public static Map<String,String> IMEIS = new HashMap<>();

	private static final String imeiStr ="{\"357784085815114\":\"560034265\",\n" +
			"\"860013906241108\":\"560034264\",\n" +
			"\"862061044060720\":\"560034263\",\n" +
			"\"686918052206103\":\"560034262\",\n" +
			"\"863744049500415\":\"560034261\",\n" +
			"\"863744049500712\":\"560034260\",\n" +
			"\"860013877776657\":\"560034259\",\n" +
			"\"355710099303708\":\"560034258\",\n" +
			"\"860013818776618\":\"560034257\",\n" +
			"\"359510080010938\":\"560034256\"}";
	static{
		try {
			IMEIS = JSON.parseObject(imeiStr, HashMap.class);
		} catch (Exception e) {
			log.error("加载OneNet配置文件失败",e);
		}
	}
	
}
