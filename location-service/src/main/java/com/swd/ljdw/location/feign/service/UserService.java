package com.swd.ljdw.location.feign.service;

import com.swd.ljdw.api.pojo.location.third.UserDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.userdto.RemoteChildIdResDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 账户service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface UserService {
	List<UserDto> getByParentLink(Long userId);
	
	Map<Long, String> getEntNameMap(Set<Long> entIds);
	
	/***
	 * 获取用户名及编号
	 * @param userIds
	 * @return
	 */
	List<UserDto> getNameAndUserId(Collection userIds);
	/**
	 * 判断是否为轨迹回放定制用户
	 */
	Boolean customUserCheck(TokenUser userDtoToken);

	/**
	 * 分页获取用户
	 * @author: saiuna
	 * @Date: 2020/11/13  17:34
	 */
	List<UserDto> getList(int pageIndex, int pageSize);

    UserDto getByUserId(Long userId);

	boolean checkDeviceAuth(TokenUser tokenUser, Long carId);

	Map<Long, String> getDeptNameMap(List<Long> deptList);

	List<RemoteEnterprise> getEntList(int pageIndex, int pageSize);


	List<Long> getAllChildId(Long entId);

}