package com.swd.ljdw.user.constant;

import lombok.Getter;

@Getter
public enum UserSearchHistoryModuleType {
	USER_SEARCH_HISTORY_MODULE_TYPE(0, "用户搜索历史记录"),
	DEVICE_SEARCH_HISTORY_MODULE_TYPE(1, "设备搜索历史记录");
	private Integer moduleType;
	private String  desc;

	UserSearchHistoryModuleType (Integer moduleType, String desc) {

		this.moduleType = moduleType;
		this.desc       = desc;
	}
}
