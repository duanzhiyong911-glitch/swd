package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.api.feign.device.RemoteCarRemindMsgService;
import com.swd.ljdw.api.pojo.device.RemoteCarRemindMsgDeleteReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarRemindMsgReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarRemindMsgResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarRemindMsgUpdateReqDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.service.CarRemindMsgService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service("carRemindMsgService")
public class CarRemindMsgServiceImpl implements CarRemindMsgService {

	@Autowired
	private RemoteCarRemindMsgService remoteCarRemindMsgService;

	@Override
	public Integer getRemindMsgPageCount(Long userId, Integer userType, Boolean readFlag) {
		RemoteCarRemindMsgReqDto reqDto = new RemoteCarRemindMsgReqDto();
		reqDto.setUserId(userId);
		reqDto.setUserType(userType);
		reqDto.setReadFlag(readFlag);
		JsonResult<RemoteCarRemindMsgResDto> jsonResult = remoteCarRemindMsgService.getRemindMsgPageCount(reqDto);
		return Optional.ofNullable(jsonResult)
				.map(JsonResult::getData)
				.map(RemoteCarRemindMsgResDto::getCarRemindMsgCount)
				.orElse(0);
	}

	@Override
	public Integer updateReadByIdsBatch(List<String> ids, Long userId, Integer userType) {
		RemoteCarRemindMsgUpdateReqDto reqDto = new RemoteCarRemindMsgUpdateReqDto();
		reqDto.setIds(ids);
		reqDto.setUserId(userId);
		reqDto.setUserType(userType);
		JsonResult<Integer> jsonResult = remoteCarRemindMsgService.updateReadByIdsBatch(reqDto);
		return Optional.ofNullable(jsonResult)
				.map(JsonResult::getData)
				.orElse(0);
	}

	@Override
	public Integer updateAllReadByUser(Long userId, Integer userType) {
		JsonResult<Integer> jsonResult = remoteCarRemindMsgService.updateAllReadByUser(userId, userType);
		return Optional.ofNullable(jsonResult)
				.map(JsonResult::getData)
				.orElse(0);
	}

	@Override
	public Integer deleteByIdsBatch(String ids, Long userId, Integer userType) {
		RemoteCarRemindMsgDeleteReqDto reqDto = new RemoteCarRemindMsgDeleteReqDto();
		reqDto.setIds(ids);
		reqDto.setUserId(userId);
		reqDto.setUserType(userType);
		JsonResult<Integer> jsonResult = remoteCarRemindMsgService.deleteByIdsBatch(reqDto);
		return Optional.ofNullable(jsonResult)
				.map(JsonResult::getData)
				.orElse(0);
	}

	@Override
	public Integer deleteAllByUser(Long userId, Integer userType, Boolean readFlag) {
		RemoteCarRemindMsgReqDto reqDto = new RemoteCarRemindMsgReqDto();
		reqDto.setUserId(userId);
		reqDto.setUserType(userType);
		reqDto.setReadFlag(readFlag);
		JsonResult<Integer> jsonResult = remoteCarRemindMsgService.deleteAllByUser(reqDto);
		return Optional.ofNullable(jsonResult)
				.map(JsonResult::getData)
				.orElse(0);
	}

}
