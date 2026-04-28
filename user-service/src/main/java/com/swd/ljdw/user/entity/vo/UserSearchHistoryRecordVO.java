package com.swd.ljdw.user.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Collections;
import java.util.List;

/**
 * @description:
 * @author: yanliang
 * @create: 2026-01-14 14:08
 **/
@Data
@Accessors (chain = true)
@ApiModel (value = "UserSearchHistoryRecordVO", description = "用户搜索历史记录")
public class UserSearchHistoryRecordVO {

	/**
	 *
	 */
	@ApiModelProperty (value = "用户搜索历史记录列表")
	private List<UserSearchHistoryVO> userSearchHistories = Collections.emptyList();


	/**
	 *
	 */
	@ApiModelProperty (value = "用户收藏的搜索历史记录列表")
	private List<UserSearchHistoryVO> collectedUserSearchHistories = Collections.emptyList();
}
