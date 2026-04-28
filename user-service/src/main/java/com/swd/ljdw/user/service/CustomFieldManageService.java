package com.swd.ljdw.user.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.dto.req.SaveUserCustomConfigReq;
import com.swd.ljdw.user.entity.dto.req.UserCustomFieldConfigUpdateReq;
import com.swd.ljdw.user.entity.dto.res.UserCustomAndDefaultConfig;
import com.swd.ljdw.user.entity.dto.res.UserCustomFieldConfigAndDictRes;
import com.swd.ljdw.user.entity.dto.req.CustomFieldDictQueryReq;

import java.util.List;

/**
 * @author lrk
 * @date 2025/12/10
 */
public interface CustomFieldManageService {

    void updateUserConfig(UserCustomFieldConfigUpdateReq updateReq, TokenUser tokenUser);

    List<UserCustomFieldConfigAndDictRes> getUserConfigAndDict(CustomFieldDictQueryReq queryReq, TokenUser tokenUser, String lang);

	/**
	 * 获取用户自定义字段配置和默认配置
	 * @param moduleType 模块类型
	 * @param tokenUser 当前用户
	 * @param lang 语言
	 * @return 用户自定义字段配置和默认配置
	 */
	UserCustomAndDefaultConfig getUserCustomAndDefaultConfig (Integer moduleType, TokenUser tokenUser, String lang);

	/**
	 * 保存或更新用户自定义列表配置
	 * @param updateReq 保存或更新用户自定义列表配置请求参数
	 * @param tokenUser 当前用户
	 */
	void saveOrUpdateUserCustomConfig (SaveUserCustomConfigReq updateReq, TokenUser tokenUser);
}
