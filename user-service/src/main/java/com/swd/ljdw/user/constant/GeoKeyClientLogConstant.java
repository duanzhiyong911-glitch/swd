package com.swd.ljdw.user.constant;

import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

/**
 * 客户端地址解析步骤编码转名称
 * @author xuejun
 * 2019年4月26日
 */
@Slf4j
public class GeoKeyClientLogConstant {

	public enum GeoKeyClientLogEnum {
		//请求KEY过程，以00开头埋点
		REQUEST_KEY_0000("0000", "开始请求"),
		REQUEST_KEY_0010("0010", "请求响应成功且有数据"),
		REQUEST_KEY_0011("0011", "请求响应成功且无数据"),
		REQUEST_KEY_0020("0020", "请求失败"),

		//PickPoint进行GEO，以01开头埋点
		PICK_POINT_KEY_0100("0100", "PickPoint_开始GEO"),
		PICK_POINT_KEY_0110("0110", "PickPoint_GEO成功且有数据"),
		PICK_POINT_KEY_0111("0111", "PickPoint_GEO成功且无数据"),
		PICK_POINT_KEY_0120("0120", "PickPoint_GEO失败"),
		PICK_POINT_KEY_0130("0130", "PickPoint_key不为空"),
		PICK_POINT_KEY_0131("0131", "PickPoint_key为空"),

		//Google进行GEO，以02开头埋点
		GOOGLE_KEY_0200("0200", "Google_开始请求"),
		GOOGLE_KEY_0210("0210", "Google_请求响应成功且有数据"),
		GOOGLE_KEY_0211("0211", "Google_请求响应成功且无数据"),
		GOOGLE_KEY_0220("0220", "Google_请求失败"),
		GOOGLE_KEY_0230("0230", "Google_Key不为空"),
		GOOGLE_KEY_0231("0231", "Google_Key为空"),

		//腾讯进行GEO，以03开头埋点
		TENCENT_KEY_0300("0300", "Tencent_开始请求"),
		TENCENT_KEY_0310("0310", "Tencent_请求响应成功且有数据"),
		TENCENT_KEY_0311("0311", "Tencent_请求响应成功且无数据"),
		TENCENT_KEY_0320("0320", "Tencent_请求失败"),
		TENCENT_KEY_0330("0330", "Tencent_key不为空"),
		TENCENT_KEY_0331("0331", "Tencent_key为空"),

		//百度进行GEO，以04开头埋点
		BAIDU_KEY_0400("0400", "Baidu_开始请求"),
		BAIDU_KEY_0410("0410", "Baidu_请求响应成功且有数据"),
		BAIDU_KEY_0411("0411", "Baidu_请求响应成功且无数据"),
		BAIDU_KEY_0420("0420", "Baidu_请求失败"),
		BAIDU_KEY_0430("0430", "Baidu_key不为空"),
		BAIDU_KEY_0431("0431", "Baidu_可以为空"),

		//本地预置GEO，以05开始埋点
		LOCAL_KEY_0500("0500", "LocalKey_开始请求"),
		LOCAL_KEY_0510("0510", "LocalKey_请求响应成功且有数据"),
		LOCAL_KEY_0511("0511", "LocalKey_请求响应成功且无数据"),
		LOCAL_KEY_0520("0520", "LocalKey_请求失败"),
		LOCAL_KEY_0530("0530", "LocalKey_预置key"),
		LOCAL_KEY_0531("0531", "LocalKey_未预置key"),

		//Mapbox进行GEO，以06开始埋点
		MAPBOX_KEY_0600("0600", "Mapbox_开始请求"),
		MAPBOX_KEY_0610("0610", "Mapbox_请求响应成功且有数据"),
		MAPBOX_KEY_0611("0611", "Mapbox_请求响应成功且无数据"),
		MAPBOX_KEY_0620("0620", "Mapbox_请求失败"),
		MAPBOX_KEY_0630("0630", "Mapbox_预置key"),
		MAPBOX_KEY_0631("0631", "Mapbox_未预置key"),

		//其它，以99开始埋点
		OTHER_KEY_9900("9900", "请求key之前网络顺畅"),
		OTHER_KEY_9901("9901", "请求key之前网络异常"),
		OTHER_KEY_9910("9910", "GEO之前网络顺畅"),
		OTHER_KEY_9911("9911", "GEO之前网络异常"),
		;

		/** 路径code */
		private String routerCode;

		/** 埋点日志信息 */
		private String logInfo;

		GeoKeyClientLogEnum(String routerCode, String logInfo) {
			this.routerCode = routerCode;
			this.logInfo = logInfo;
		}

		public String getRouterCode() {
			return routerCode;
		}

		public String getLogInfo() {
			return logInfo;
		}
	}

	public static String getRouterName(String routerCode) {
		String logInfo = "";
		for (GeoKeyClientLogEnum clientLogEnum : GeoKeyClientLogEnum.values()) {
			if (Objects.equals(routerCode, clientLogEnum.getRouterCode())) {
				logInfo = clientLogEnum.getLogInfo();
			}
		}
		return logInfo;

	}
	
}
