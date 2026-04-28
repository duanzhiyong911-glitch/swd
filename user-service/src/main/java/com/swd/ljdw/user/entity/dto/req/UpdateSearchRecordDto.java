package com.swd.ljdw.user.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description: 更新历史收藏记录
 * @author: yanliang
 * @create: 2026-01-26 11:15
 **/
@Data
public class UpdateSearchRecordDto {

	@ApiModelProperty (value = "搜索记录id")
	private Long id;

	@ApiModelProperty (value = "是否收藏，0-否，1-是 不填则默认否")
	private Integer isCollected;
}
