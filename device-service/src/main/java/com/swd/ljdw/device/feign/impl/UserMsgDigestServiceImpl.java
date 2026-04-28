package com.swd.ljdw.device.feign.impl;

import com.swd.ljdw.api.feign.user.RemoteUserMsgDigestService;
import com.swd.ljdw.api.pojo.user.usermsgdigestdto.*;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.convertor.UserMsgDigestConvertor;
import com.swd.ljdw.device.entity.dto.mid.UserMsgDigestDto;
import com.swd.ljdw.device.feign.UserMsgDigestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service("userMsgDigestService")  
public class UserMsgDigestServiceImpl implements UserMsgDigestService {
	
	@Autowired
	private RemoteUserMsgDigestService remoteUserMsgDigestService;
	
	@Override
	public List<UserMsgDigestDto> listByDetailIds(String detailIds, Long userId, Integer userType) {
		ListByDetailIdsDto dto = new ListByDetailIdsDto();
		dto.setDetailIds(detailIds);
		dto.setFkId(userId);
		dto.setFkIdType(userType);
		JsonResult<List<RemoteUserMsgDigest>> jsonResult = remoteUserMsgDigestService.listByDetailIds(dto);
		return Optional.ofNullable(jsonResult)
				.map(JsonResult::getData)
				.map(UserMsgDigestConvertor.INSTANCE::remoteDtoListToDtoList)
				.orElse(null);
	}

	@Override
	public Integer insert(UserMsgDigestDto userMsgDigestDto) {
		JsonResult<Integer> jsonResult = remoteUserMsgDigestService.insert(UserMsgDigestConvertor.INSTANCE.dtoToRemoteDto(userMsgDigestDto));
		return Optional.ofNullable(jsonResult)
				.map(JsonResult::getData)
				.orElse(null);
	}

	@Override
	public Integer insertBatch(List<UserMsgDigestDto> userMsgDigestDtoList) {
		JsonResult<Integer> jsonResult = remoteUserMsgDigestService.insertBatch(UserMsgDigestConvertor.INSTANCE.dtoListToRemoteDtoList(userMsgDigestDtoList));
		return Optional.ofNullable(jsonResult)
				.map(JsonResult::getData)
				.orElse(null);
	}

	@Override
	public void updateAllReadByUserAndKind(Integer primaryKind, Long userId, Integer userType, Integer minorKind) {
		UpdateAllReadByUserAndKindDto dto = new UpdateAllReadByUserAndKindDto(primaryKind, userId, userType, minorKind);
		remoteUserMsgDigestService.updateAllReadByUserAndKind(dto);
	}

	@Override
	public Integer deleteAllByUserAndKind(Integer primaryKind, Long userId, Integer userType, Boolean readFlag, Integer minorKind) {
		DeleteAllByUserAndKindDto dto = new DeleteAllByUserAndKindDto();
		dto.setPrimaryKind(primaryKind);
		dto.setFkId(userId);
		dto.setFkIdType(userType);
		dto.setReadFlag(readFlag);
		dto.setMinorKind(minorKind);
		JsonResult<Integer> jsonResult = remoteUserMsgDigestService.deleteAllByUserAndKind(dto);
		return Optional.ofNullable(jsonResult)
				.map(JsonResult::getData)
				.orElse(null);
	}
	
	@Override
	public void updateReadBatch(String ids, Map<Integer,String> kindAndIds, Long userId, Integer userType) {
		UpdateReadBatchDto dto = new UpdateReadBatchDto();
		dto.setIds(ids);
		dto.setKindAndIds(kindAndIds);
		dto.setFkId(userId);
		dto.setFkIdType(userType);
		remoteUserMsgDigestService.updateReadBatch(dto);
	}
	
	@Override
	public void updateReadAll(List<Integer> primaryKinds, Long userId, Integer userType, Integer minorKind) {
		UpdateReadAllDto dto = new UpdateReadAllDto();
		dto.setPrimaryKind(primaryKinds);
		dto.setFkId(userId);
		dto.setFkIdType(userType);
		dto.setMinorKind(minorKind);
		remoteUserMsgDigestService.updateReadAll(dto);
	}

	@Override
	public void deleteBatch(String ids, Map<Integer,String> kindAndIds, Long userId, Integer userType) {
		UpdateReadBatchDto dto = new UpdateReadBatchDto(ids, kindAndIds, userId, userType);
		remoteUserMsgDigestService.deleteBatch(dto);
	}

	@Override
	public void deleteAll(List<Integer> primaryKinds, Long userId, Integer userType, Boolean readFlag, Integer alarmType) {
		DeleteAllDto dto = new DeleteAllDto(primaryKinds, userId, userType, readFlag, alarmType);
		remoteUserMsgDigestService.deleteAll(dto);
	}

	@Override
	public void deleteByDetailId(String detailId, Long fkId) {
		DeleteByDetailIdDto deleteByDetailIdDto = new DeleteByDetailIdDto(detailId, fkId);
		remoteUserMsgDigestService.deleteByDetailId(deleteByDetailIdDto);
	}

	@Override
	public void deleteByDetailIds(List<String> detailIds, Long userId, Integer userType) {
		DeleteByDetailIdsDto dto = new DeleteByDetailIdsDto();
		dto.setMaintainMsgIds(detailIds);
		dto.setFkId(userId);
		dto.setFkIdType(userType);
		remoteUserMsgDigestService.deleteByDetailIds(dto);
	}

}
