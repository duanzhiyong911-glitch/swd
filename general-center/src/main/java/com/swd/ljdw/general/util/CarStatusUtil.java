package com.swd.ljdw.general.util;

import java.util.HashMap;
import java.util.Map;

/**
 * 车辆状态解析工具类
 * @author Leon
 * 2019年3月4日 下午7:29:05
 */
public class CarStatusUtil {

	public static String parseExData(String key, String exData) {
		String value = null;
		if(exData!=null&&exData.length()>0){
			Map<String,String> kv=new HashMap<String,String>();
			
			String[] extArray=exData.split(";");
			if(extArray.length>0){
				for(String ext:extArray){
					String[] extKV=ext.split("=");
					if(extKV.length==2){
						kv.put(extKV[0], extKV[1]);
					}
				}
			}
			
			value=kv.get(key);
		}
		
		return value;
	}


}
