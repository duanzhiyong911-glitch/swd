package com.swd.ljdw.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.constant.UserSearchHistoryModuleType;
import com.swd.ljdw.user.entity.dto.req.SearchHistoryRecordReqDto;
import com.swd.ljdw.user.entity.pojo.UserSearchHistory;
import com.swd.ljdw.user.entity.vo.UserSearchHistoryRecordVO;
import com.swd.ljdw.user.entity.vo.UserSearchHistoryVO;
import com.swd.ljdw.user.mapper.core.UserSearchHistoryMapper;
import com.swd.ljdw.user.service.UserSearchHistoryService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @description:
 * @author: yanliang
 * @create: 2026-01-14 13:52
 **/
@Service
public class UserSearchHistoryServiceImpl implements UserSearchHistoryService {

	@Resource
	private UserSearchHistoryMapper userSearchHistoryMapper;

	@Override
	public UserSearchHistoryRecordVO listUserSearchHistory (Long targetEntId, TokenUser tokenUser) {

		if (Objects.isNull(targetEntId) && Objects.nonNull(tokenUser)) {
			targetEntId = tokenUser.getUserId();
		}
		UserSearchHistoryRecordVO userSearchHistoryRecordVO = new UserSearchHistoryRecordVO();
		//搜索历史列表
		List<UserSearchHistory> userSearchHistories = selectUserSearchHistory(targetEntId, UserSearchHistoryModuleType.USER_SEARCH_HISTORY_MODULE_TYPE.getModuleType(), null);
		if(CollectionUtil.isNotEmpty(userSearchHistories)){
			userSearchHistoryRecordVO.setUserSearchHistories(BeanUtil.copyToList(userSearchHistories, UserSearchHistoryVO.class));
		}

		//收藏的搜索历史列表
		List<UserSearchHistory> collectedUserSearchHistories = selectUserSearchHistory(targetEntId, UserSearchHistoryModuleType.USER_SEARCH_HISTORY_MODULE_TYPE.getModuleType(), 1);
		if(CollectionUtil.isNotEmpty(collectedUserSearchHistories)){
			userSearchHistoryRecordVO.setCollectedUserSearchHistories(BeanUtil.copyToList(collectedUserSearchHistories, UserSearchHistoryVO.class));
		}
		return userSearchHistoryRecordVO;
	}

	@Override
	public void saveSearchHistoryRecord (SearchHistoryRecordReqDto recordReqDto, TokenUser tokenUser) {

		if (Objects.isNull(recordReqDto) || Objects.isNull(tokenUser)) {
			return;
		}
		Long targetEntId = Objects.isNull(recordReqDto.getTargetEntId()) ? tokenUser.getUserId() : recordReqDto.getTargetEntId();
		UserSearchHistory history = new LambdaQueryChainWrapper<>(userSearchHistoryMapper)
				.eq(UserSearchHistory::getEntId, targetEntId)
				.eq(UserSearchHistory::getKeyWord, recordReqDto.getKeyWord())
				.eq(UserSearchHistory::getModuleType, UserSearchHistoryModuleType.USER_SEARCH_HISTORY_MODULE_TYPE.getModuleType())
				.one();
		if (Objects.isNull(history)) {
			UserSearchHistory userSearchHistory = new UserSearchHistory();
			userSearchHistory.setKeyWord(recordReqDto.getKeyWord());
			userSearchHistory.setEntId(targetEntId);
			userSearchHistory.setModuleType(UserSearchHistoryModuleType.USER_SEARCH_HISTORY_MODULE_TYPE.getModuleType());
			userSearchHistoryMapper.insert(userSearchHistory);
			return;
		}
		history.setCreatedTime(new Date());
		userSearchHistoryMapper.updateById(history);
	}

	@Override
	public void updateSearchRecord (Long id, Integer isCollected, TokenUser tokenUser) {
		if (Objects.isNull(id) || Objects.isNull(tokenUser)) {
			return;
		}
		UserSearchHistory userSearchHistory = new UserSearchHistory();
		userSearchHistory.setId(id);
		userSearchHistory.setIsCollected(Objects.isNull(isCollected) ? 0 : isCollected);
		if (Objects.nonNull(isCollected) && isCollected == 1) {
			userSearchHistory.setCollectedTime(new Date());
		}
		userSearchHistoryMapper.updateById(userSearchHistory);
	}

	@SuppressWarnings({"unchecked", "varargs"})
	private List<UserSearchHistory> selectUserSearchHistory (Long targetEntId, Integer moduleType, Integer isCollected) {

		//根据是否查询收藏记录，则按收藏时间排序，否则按创建时间倒序排序
		SFunction<UserSearchHistory, Date> orderField =
				Objects.nonNull(isCollected) ? UserSearchHistory::getCollectedTime : UserSearchHistory::getCreatedTime;

		return new LambdaQueryChainWrapper<>(userSearchHistoryMapper)
				.eq(UserSearchHistory::getEntId, targetEntId)
				.eq(UserSearchHistory::getModuleType, moduleType)
				.eq(Objects.nonNull(isCollected), UserSearchHistory::getIsCollected, isCollected)
				.orderByDesc(orderField)
				.last("limit 5")
				.list();
	}
}
