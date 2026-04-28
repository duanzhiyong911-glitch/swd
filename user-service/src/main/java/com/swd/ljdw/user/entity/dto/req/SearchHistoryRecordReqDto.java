package com.swd.ljdw.user.entity.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description: 请求参数
 * @author: yanliang
 * @create: 2026-01-14 14:30
 **/
@Data
@ApiModel (value = "搜索历史记录请求参数")
public class SearchHistoryRecordReqDto {

	/**
	 * 搜索关键词
	 */
	@ApiModelProperty (value = "搜索关键词", required = true, example = "张三")
	private String keyWord;

	/**
	 * 目标客户id，不填则默认当前调用接口客户id
	 */
	@ApiModelProperty (value = "目标客户id，不填则默认当前调用接口客户id", required = false)
	private Long targetEntId;

}
