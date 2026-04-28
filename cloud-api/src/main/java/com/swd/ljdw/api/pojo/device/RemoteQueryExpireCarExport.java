package com.swd.ljdw.api.pojo.device;

import lombok.Builder;
import lombok.Data;

import javax.servlet.http.HttpServletResponse;

/**
 * 车辆统计
 * @author Leon 
 * 2017年10月17日 下午1:25:07
 */
@Data
@Builder
public class RemoteQueryExpireCarExport {
	private Long userId;
	private Boolean recursion;
	private Integer serviceState;
	private Integer type;
	private Integer startTime;
	private Integer endTime;
	private Integer mapType;
	private HttpServletResponse response;

}
