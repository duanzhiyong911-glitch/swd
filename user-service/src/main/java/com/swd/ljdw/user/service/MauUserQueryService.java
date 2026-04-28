package com.swd.ljdw.user.service;

import com.swd.ljdw.api.pojo.user.userdto.RemoteUserEnterpriseSimpleDto;

import java.util.List;

/**
 * MAU查询用户
 * @author Mayn
 */
public interface MauUserQueryService {

	/**
	 * getUserByAccounts 方法优化版
	 * @param entIds 客户企业id
	 * @param queryMaxLevel 查询层级
	 * @param queryType 查询类型 1查询经销商用户 2查询普通客户
	 */
	List<RemoteUserEnterpriseSimpleDto> queryUserByEntIdsWithQueryLevelAndType (List<String> entIds, Integer queryMaxLevel,Integer queryType);}
