package com.swd.ljdw.multimedia.util;


import com.swd.ljdw.commons.constant.PlatformConstant;
import lombok.extern.slf4j.Slf4j;

/**
 * 日志工具类
 * @author Leon
 * 2017年7月29日 下午3:28:02
 */
@Slf4j
public class LogUtil {

	/**
	 * info信息
	 * @param message
	 */
	public static void info(String message){
		log.info(message);
	}

	/**
	 * 占位符
	 * @author: saiuna
	 * @Date: 2020/9/15  17:05
	 */
	public static void info(String message, Object ...args){
		log.info(message, args);
	}
	
	/**
	 * warn信息
	 * @param message
	 */
	public static void warn(String message){
		log.warn(message);
	}


	/**
	 * warn信息
	 * @author: saiuna
	 * @Date: 2020/9/15  17:05
	 */
	public static void warn(String messag, Object ...args){
		log.warn(messag, args);
	}

	/**
	 * 异常
	 * @param message
	 * @param e
	 */
	public static void error(String message,Exception e){
		log.error(message, e);
	}

	public static void error(String message,Object ...args){
		log.error(message, args);
	}
	
	public static void timeLog(String message) {
		if(PlatformConstant.timeLogFlag) {
			log.info(message);
		}
	}
	
	public static void debug(String msg){
		log.debug(msg);
	
	}

	/**
	 * 
	 * @author: saiuna
	 * @Date: 2020/9/15  17:08
	 */
	public static void debug(String msg, Object ...args){
		log.debug(msg, args);
	}

}
