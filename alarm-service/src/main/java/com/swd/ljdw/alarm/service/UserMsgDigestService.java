package com.swd.ljdw.alarm.service;


import com.swd.ljdw.alarm.entity.po.UserMsgDigest;

import java.util.List;
import java.util.Map;

/**
 * @author admin
 */
public interface UserMsgDigestService {
	
	List<UserMsgDigest> listByDetailIds(String detailIds, Long userId, Integer userType);

	Integer insert(UserMsgDigest userMsgDigest);

	Integer insertBatch(List<UserMsgDigest> userMsgDigests);
	
	Integer updateReadByIdsBatch(String ids, Long userId, Integer userType);

	Integer deleteByIdsBatch(String ids, Long userId, Integer userType);
	
	Integer deleteAllByUserAndKind(Integer primaryKind, Long userId, Integer userType, Boolean readFlag, Integer minorKind);

	void updateReadBatch(String ids, Map<Integer,String> kindAndIds, Long userId, Integer userType);

	void deleteBatch(String ids, Map<Integer,String> kindAndIds, Long userId, Integer userType);
	
	void delete(String digestId);

	void deleteAll(List<Integer> primaryKinds, Long objectId, Integer objectType, Boolean readFlag, Integer minorKind);
}