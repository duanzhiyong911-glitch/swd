package com.swd.ljdw.location.constant.address;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Optional;

/**
 * @author Mayn
 */

@Getter
public enum GoogleRespStatus {

	OK("OK", "请求google地址解析接口成功"),
	ZERO_RESULTS("ZERO_RESULTS", "google地址解析地理编码成功，未返回任何结果，请检查地址是否有效"),
	OVER_DAILY_LIMIT("OVER_DAILY_LIMIT", "请检查google账号是否启用结算功能或超出了您设定的用量上限"),
	OVER_QUERY_LIMIT("OVER_QUERY_LIMIT", "google key使用次数超出配额，请检查配额"),
	REQUEST_DENIED("REQUEST_DENIED", "google 拒绝了您的地址解析请求"),
	INVALID_REQUEST("INVALID_REQUEST", "本次google地址查询 缺少查询参数"),
	UNKNOWN_ERROR("UNKNOWN_ERROR", "google服务器异常，无法处理该解析请求");

	public static final String common = "google 地址解析异常";

	GoogleRespStatus (String status, String desc) {

		this.status = status;
		this.desc   = desc;
	}


	public static String getDefaultDesc () {

		return common;
	}
	/**
	 * 根据状态码判断是否需要重试
	 * @param status 状态
	 */
	public static boolean isNeedRetryStatus (String status) {

		return StringUtils.equalsAny(status, OVER_DAILY_LIMIT.getStatus(), OVER_QUERY_LIMIT.getStatus(), REQUEST_DENIED.getStatus(), UNKNOWN_ERROR.getStatus());
	}

	public static String getRespDescByStatus (String status) {

		if (StringUtils.isBlank(status)) {
			return common;
		}
		Optional<String> desc = Arrays
				.stream(GoogleRespStatus.values())
				.filter(s -> StringUtils.equals(s.status, status))
				.map(GoogleRespStatus::getDesc)
				.findFirst();
		return desc.orElse(common);
	}

	public static boolean success (String status) {

		return OK.status.equals(status);
	}

	private String status;
	private String desc;
}
