package com.swd.ljdw.user.service;

import com.swd.ljdw.api.pojo.user.usermsgdigestdto.DeleteByDetailIdDto;
import com.swd.ljdw.user.entity.pojo.UserMsgDigest;
import com.swd.ljdw.user.entity.pojo.query.UserMsgDigestReq;
import com.swd.ljdw.user.entity.dto.mid.ActivityUserMsgDigestDto;

import java.util.List;
import java.util.Map;

public interface UserMsgDigestService {
	
	List<UserMsgDigest> listByUser(Long fkId, Integer fkIdType);
	
	List<UserMsgDigest> listByDetailIds(String detailIds, Long fkId, Integer fkIdType);

	/**
	 * 查询站内消息未读数量
	 * @param fkId
	 * @param fkIdType
	 * @param readFlag
	 * @param tempType
	 * @return
	 */
	Integer pageCount(Long fkId, Integer fkIdType, Boolean readFlag, Integer tempType);

	/**
	 * 查询消息通知未读数量
	 * @param fkId
	 * @param fkIdType
	 * @param readFlag
	 * @param tempType
	 * @return
	 */
	Integer getAllUnReadCount(Long fkId, Integer fkIdType, Boolean readFlag, Integer tempType);

	List<ActivityUserMsgDigestDto> getUnread(Long fkId, Integer fkIdType, Integer tempType);
	
	List<UserMsgDigest> listByPage(Long fkId, Integer fkIdType, Boolean readFlag, Integer rowCount, Integer pageNO);
	
	Integer insert(UserMsgDigest userMsgDigest);

	Integer insertBatch(List<UserMsgDigest> userMsgDigests);
	
	Integer updateReadByIdsBatch(String ids, Long fkId, Integer fkIdType);
	
	Integer updateAllReadByUser(Long fkId, Integer fkIdType);
	
	Integer updateAllReadByUserAndKind(Integer primaryKind, Long fkId, Integer fkIdType, Integer minorKind);
	
	Integer deleteByIdsBatch(String ids, Long fkId, Integer fkIdType);
	
	Integer deleteAllByUserAndKind(Integer primaryKind, Long fkId, Integer fkIdType, Boolean readFlag, Integer minorKind);

	void updateReadBatch(String ids, Map<Integer,String> kindAndIds, Long fkId, Integer fkIdType);
	
	void updateReadAll(List<Integer> primaryKinds, Long fkId, Integer fkIdType, Integer minorKind);

	Integer updateReadAllNew(List<Integer> primaryKinds, Long fkId, Integer fkIdType, Integer minorKind);

	void updateRead(Long fkId, Integer fkIdType, String detailId);
	
	void deleteBatch(String ids, Map<Integer,String> kindAndIds, Long fkId, Integer fkIdType);
	
	void delete(String digestId);
	
	void deleteAll(List<Integer> primaryKinds, Long fkId, Integer fkIdType, Boolean readFlag, Integer minorKind);

	void deleteByDetailId(DeleteByDetailIdDto deleteByDetailIdDto);

	void deleteByDetailIds(List<String> detailId, Long fkId, Integer fkIdType);

    Integer pageCount(UserMsgDigestReq req);

	List<UserMsgDigest> listByPage(UserMsgDigestReq req);
}