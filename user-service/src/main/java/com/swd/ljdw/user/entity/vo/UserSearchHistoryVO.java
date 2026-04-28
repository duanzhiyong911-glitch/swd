package com.swd.ljdw.user.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description: 搜索历史记录
 * @author: yanliang
 * @create: 2026-01-14 13:53
 **/

@Data
@ApiModel (value = "UserSearchHistoryVO", description = "搜索历史记录")
public class UserSearchHistoryVO {

	/**
	 * 搜索历史记录id
	 */
	@ApiModelProperty (value = "搜索历史记录id", example = "1")
	private Integer id;

	/**
	 * 搜索关键词
	 */
	@ApiModelProperty (value = "搜索关键词", example = "张三")
	private String keyWord;

	/**
	 * 是否收藏，0-否，1-是
	 */
	@ApiModelProperty (value = "记录是否收藏，0-否，1-是", example = "0")
	private Integer isCollected;

}
