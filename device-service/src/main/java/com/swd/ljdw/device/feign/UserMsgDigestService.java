package com.swd.ljdw.device.feign;

import com.swd.ljdw.device.entity.dto.mid.UserMsgDigestDto;

import java.util.List;
import java.util.Map;

public interface UserMsgDigestService {

	List<UserMsgDigestDto> listByDetailIds(String detailIds, Long userId, Integer userType);

	Integer insert(UserMsgDigestDto userMsgDigest);

	Integer insertBatch(List<UserMsgDigestDto> userMsgDigests);

	void updateAllReadByUserAndKind(Integer primaryKind, Long userId, Integer userType, Integer minorKind);

	Integer deleteAllByUserAndKind(Integer primaryKind, Long userId, Integer userType, Boolean readFlag, Integer minorKind);

	void updateReadBatch(String ids, Map<Integer,String> kindAndIds, Long userId, Integer userType);

	void updateReadAll(List<Integer> primaryKinds, Long userId, Integer userType, Integer minorKind);

	void deleteBatch(String ids, Map<Integer,String> kindAndIds, Long userId, Integer userType);

	void deleteAll(List<Integer> primaryKinds, Long userId, Integer userType, Boolean readFlag, Integer minorKind);

	void deleteByDetailId(String detailId, Long fkId);

	void deleteByDetailIds(List<String> detailId, Long userId, Integer userType);

}