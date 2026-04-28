package com.swd.ljdw.general.entity.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 图片
 * 
 * @author Leon 2015-11-12 下午01:46:39
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SentinelOpenapiUserCall {
	private Long id;
	private String redisKey;
	private Long callNum;
	private Long entId;
	private String callTime;

	private String createTime;

}
