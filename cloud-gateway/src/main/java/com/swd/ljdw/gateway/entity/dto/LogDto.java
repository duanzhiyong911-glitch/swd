package com.swd.ljdw.gateway.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.List;


/**
 * 网关流日志信息
 * @author ivanhuang
 */
@Slf4j
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LogDto implements Serializable {

	private static final long serialVersionUID = 1L;

	/** 接口 uri */
	private String uri;

	/** 请求方式 */
	private String reqType;

	/** 请求来源 */
	private String reqSource;

	/** 请求开始时间 格式 yyyy-MM-dd HH:MM:ss */
	private String reqTime;

	/** 请求参数 */
	private String reqParam;

	/** 用户ID */
	private String userId;

	/** 前端访问域名 */
	private String userHost;

	/** 用户访问 IP */
	private String userIp;

	/** 响应时间 格式 yyyy-MM-dd HH:MM:ss */
	private String resTime;

	/** 响应代码 */
	private Integer resCode;

	/** 返回数据大小 */
	private Integer resSize;

}
