package com.swd.ljdw.user.service;

import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.entity.dto.res.GetChildStrucResDto;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.pojo.vo.UserVo;

import java.util.List;

/**
 * 结构service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface StructureService {

	/**
	 * 首页-状态统计
	 * @param user           用户
	 * @param includeSubFlag 是否包含下级
	 * @param targetUserId   目标用户id
	 * @return userVo
	 */
//	UserVo getCarStatusCount(User user, Boolean includeSubFlag, Long targetUserId);

    List<GetChildStrucResDto> getChildStruc(Long targetEntId, Integer expirTimeStatus, Integer expirStatus);
}