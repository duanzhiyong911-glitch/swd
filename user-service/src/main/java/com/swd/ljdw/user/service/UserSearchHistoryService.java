package com.swd.ljdw.user.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.dto.req.SearchHistoryRecordReqDto;
import com.swd.ljdw.user.entity.vo.UserSearchHistoryRecordVO;

/**
 * @author Mayn
 */
public interface UserSearchHistoryService {

	/**
	 * 获取用户搜索历史记录
	 *
	 * @param targetEntId 用户id
	 * @param tokenUser   当前登录用户
	 * @return 用户搜索历史记录
	 */
	UserSearchHistoryRecordVO listUserSearchHistory (Long targetEntId, TokenUser tokenUser);

	/**
	 * 保存用户搜索历史记录
	 *
	 * @param recordReqDto 搜索历史记录请求参数
	 * @param tokenUser    当前登录用户
	 */
	void saveSearchHistoryRecord (SearchHistoryRecordReqDto recordReqDto, TokenUser tokenUser);

	/**
	 * 更新用户搜索历史记录
	 *
	 * @param id          搜索历史记录id
	 * @param isCollected 是否收藏，0-否，1-是
	 * @param tokenUser   当前登录用户
	 */
	void updateSearchRecord (Long id, Integer isCollected, TokenUser tokenUser);
}
