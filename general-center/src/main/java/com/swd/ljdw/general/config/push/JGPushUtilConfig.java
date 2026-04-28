package com.swd.ljdw.general.config.push;

import cn.hutool.core.text.CharSequenceUtil;
import cn.jpush.api.JPushClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;

import java.util.HashMap;
import java.util.Map;

/**
 * 极光推送参数配置
 * @author Leon
 * 2018年4月26日 下午4:03:20
 */
@Slf4j
public class JGPushUtilConfig {
	/**
	 * 极光推送客户端map
	 * key: clientType
	 * value: 极光推送客户端
	 */
	public static final Map<Integer, JPushClient> JPUSH_CLIENT_MAP = new HashMap<>();
	/**是否是生产环境*/
	public static Boolean isProduction = true;

	public static void init(Environment environment){
		String isProductionStr = environment.getProperty("jpush.isProduction");
		isProduction = CharSequenceUtil.isEmpty(isProductionStr) || Boolean.parseBoolean(isProductionStr);
		String applications = environment.getProperty("jpush.applications");
		if(CharSequenceUtil.isBlank(applications)){
			log.error("应用设置为空！");
			return;
		}
		for(String type :applications.split(",")){
			String clientTypeStr = environment.getProperty(CharSequenceUtil.format("jpush.{}.clientType",type));
			String masterSecret = environment.getProperty(CharSequenceUtil.format("jpush.{}.masterSecret",type));
			String appKey = environment.getProperty(CharSequenceUtil.format("jpush.{}.appKey",type));
			if(CharSequenceUtil.isNotBlank(clientTypeStr)
					&& CharSequenceUtil.isNotBlank(masterSecret) && CharSequenceUtil.isNotBlank(appKey) ){
				JPUSH_CLIENT_MAP.put(Integer.valueOf(clientTypeStr), new JPushClient(masterSecret, appKey));
				log.info(CharSequenceUtil.format("{}推送信息加载成功！"),type);
			}else {
				log.error(CharSequenceUtil.format("{}推送信息加载失败！",type));
			}
		}
	}
}
