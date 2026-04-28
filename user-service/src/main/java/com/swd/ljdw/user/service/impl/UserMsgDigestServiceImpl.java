package com.swd.ljdw.user.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.pojo.user.usermsgdigestdto.DeleteByDetailIdDto;
import com.swd.ljdw.commons.util.ShardingIdHandlerUtil;
import com.swd.ljdw.user.constant.UserMsgDigestKindConstant;
import com.swd.ljdw.user.entity.dto.mid.ActivityUserMsgDigestDto;
import com.swd.ljdw.user.entity.pojo.UserMsgDigest;
import com.swd.ljdw.user.entity.pojo.query.UserMsgDigestReq;
import com.swd.ljdw.user.mapper.sharding.UserMsgDigestDao;
import com.swd.ljdw.user.service.CarAlarmService;
import com.swd.ljdw.user.service.CarMaintenanceMsgService;
import com.swd.ljdw.user.service.CarRemindMsgService;
import com.swd.ljdw.user.service.UserMsgDigestService;
import com.swd.ljdw.user.util.ListUtils;
import com.swd.ljdw.user.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.*;

@Slf4j
@Service("userMsgDigestService")  
public class UserMsgDigestServiceImpl implements UserMsgDigestService{
	
	@Autowired(required = false)
	private UserMsgDigestDao userMsgDigestDao;
	@Autowired
	private CarRemindMsgService carRemindMsgService;
	@Autowired
	private CarAlarmService carAlarmService;
	@Autowired
	private CarMaintenanceMsgService carMaintenanceMsgService;

	/**
	 * 使用sharding第一次查询很慢，启动的时候预加载
	 */
	@PostConstruct
	private void init(){
		new Thread(new Runnable() {
			@Override
			public void run() {
				listByUser(100086L,0);
				log.info("使用sharding第一次查询很慢，启动的时候预加载");
			}
		}).start();
	}

	@Override
	public List<UserMsgDigest> listByUser(Long fkId, Integer fkIdType) {
		Map<String, Object> params = new HashMap<>();
		params.put("fkId", fkId);
		params.put("fkIdType", fkIdType);
		return userMsgDigestDao.listByUser(params);
	}
	
	@Override
	public List<UserMsgDigest> listByDetailIds(String detailIds, Long fkId, Integer fkIdType) {
		List<String> idList = Arrays.asList(detailIds.split(","));
		if(idList==null||idList.size()==0) {
			return new ArrayList<UserMsgDigest>();
		}
		Map<String, Object> params = new HashMap<>();
		params.put("detailIds", idList);
		params.put("fkId", fkId);
		params.put("fkIdType", fkIdType);
		return userMsgDigestDao.listByDetailIds(params);
	}

	@Override
	public Integer pageCount(Long fkId, Integer fkIdType, Boolean readFlag, Integer tempType) {
		Map<String, Object> params = new HashMap<>();
		params.put("fkId", fkId);
		params.put("fkIdType", fkIdType);
		params.put("readFlag", readFlag);
		tempType = tempType == null ? 1 : tempType;
		params.put("tempType", tempType);
		return userMsgDigestDao.pageCount(params);
	}

	@Override
	public Integer getAllUnReadCount(Long fkId, Integer fkIdType, Boolean readFlag, Integer tempType) {
		Map<String, Object> params = new HashMap<>();
		params.put("fkId", fkId);
		params.put("fkIdType", fkIdType);
		params.put("readFlag", readFlag);
		tempType = tempType == null ? 1 : tempType;
		params.put("tempType", tempType);
		return userMsgDigestDao.getAllUnReadCount(params);

	}

	@Override
	public List<ActivityUserMsgDigestDto> getUnread(Long fkId, Integer fkIdType, Integer tempType) {
		Map<String, Object> params = new HashMap<>();
		params.put("fkId", fkId);
		params.put("fkIdType", fkIdType);
		params.put("readFlag", Boolean.FALSE);
		tempType = tempType == null ? 1 : tempType;
		params.put("tempType", tempType);
		return userMsgDigestDao.getUnRead(params);
	}

	@Override
	public List<UserMsgDigest> listByPage(Long fkId, Integer fkIdType, Boolean readFlag, Integer rowCount, Integer pageNO) {
		if(fkId==null||fkIdType==null) {
			return new ArrayList<UserMsgDigest>();
		}
		Map<String, Object> params = new HashMap<>();
		params.put("fkId", fkId);
		params.put("fkIdType", fkIdType);
		params.put("readFlag", readFlag);
		params.put("rowCount", rowCount);
		params.put("rowIndex", rowCount*(pageNO-1));
		return userMsgDigestDao.listByPage(params);
	}

	@Override
	public Integer insert(UserMsgDigest userMsgDigest) {
		return userMsgDigestDao.insert(userMsgDigest);
	}

	@Override
	public Integer insertBatch(List<UserMsgDigest> userMsgDigests) {
		if(userMsgDigests==null||userMsgDigests.size()==0) {
			return 0;
		}
		return userMsgDigestDao.insertBatch(userMsgDigests);
	}

	@Override
	public Integer updateReadByIdsBatch(String ids, Long fkId, Integer fkIdType) {
		if(fkId==null||fkIdType==null) {
			return 0;
		}
		List<String> idList = StringUtil.getList(ids, ",", String.class);
		if(idList==null||idList.size()==0) {
			return 0;
		}
		Map<String, Object> params = new HashMap<>();
		params.put("digestIds", idList);
		params.put("fkId", fkId);
		params.put("fkIdType", fkIdType);
		return userMsgDigestDao.updateReadByIdsBatch(params);
	}
	
	@Override
	public Integer updateAllReadByUser(Long fkId, Integer fkIdType) {
		Map<String, Object> params = new HashMap<>();
		params.put("fkId", fkId);
		params.put("fkIdType", fkIdType);
		return userMsgDigestDao.updateAllReadByUser(params);
	}
	
	@Override
	public Integer updateAllReadByUserAndKind(Integer primaryKind, Long fkId, Integer fkIdType, Integer minorKind) {
		Map<String, Object> params = new HashMap<>();
		params.put("primaryKind", primaryKind);
		params.put("fkId", fkId);
		params.put("fkIdType", fkIdType);
		params.put("minorKind", minorKind);
		return userMsgDigestDao.updateAllReadByUserAndKind(params);
	}

	@Override
	public Integer deleteByIdsBatch(String ids, Long fkId, Integer fkIdType) {
		List<String> idList = StringUtil.getList(ids, ",", String.class);
		if(idList==null||idList.size()==0) {
			return 0;
		}
		Map<String, Object> params = new HashMap<>();
		params.put("ids", idList);
		params.put("fkId", fkId);
		params.put("fkIdType", fkIdType);
		return userMsgDigestDao.deleteByIdsBatch(params);
	}

	@Override
	public Integer deleteAllByUserAndKind(Integer primaryKind, Long fkId, Integer fkIdType, Boolean readFlag, Integer minorKind) {
		return userMsgDigestDao.deleteAllByUserAndKind(primaryKind, fkId, fkIdType, readFlag, minorKind);
	}
	
	@Override
//	@Transactional
	public void updateReadBatch(String ids, Map<Integer,String> kindAndIds, Long fkId, Integer fkIdType) {
		updateReadByIdsBatch(ids, fkId, fkIdType);
		
		for(Map.Entry<Integer, String> entry:kindAndIds.entrySet()) {
			int primaryKind = entry.getKey();
			String kindIds = entry.getValue();
			List<String> idList = Arrays.asList(kindIds.split(","));
			List<List<String>> lists = ListUtils.subList(idList, 1000);
			for (List<String> sub : lists) {
				if(UserMsgDigestKindConstant.ALARM.equals(primaryKind)) {
					carAlarmService.updateReadByIdsBatch(sub, fkId, fkIdType);
					continue;
				}

				if(UserMsgDigestKindConstant.REMIND.equals(primaryKind)) {
					carRemindMsgService.updateReadByIdsBatch(sub, fkId, fkIdType);
					continue;
				}
				if(UserMsgDigestKindConstant.MAINTENANCE.equals(primaryKind)) {
					carMaintenanceMsgService.updateReadByIdsBatch(sub, fkId, fkIdType);
					continue;
				}
			}
		}
		
	}
	
	@Override
//	@Transactional
	public void updateReadAll(List<Integer> primaryKinds, Long fkId, Integer fkIdType, Integer minorKind) {
		for(Integer primaryKind:primaryKinds) {
			if(UserMsgDigestKindConstant.ALARM.equals(primaryKind)) {
				updateAllReadByUserAndKind(primaryKind, fkId, fkIdType, minorKind);
				carAlarmService.updateAllReadByUser(fkId, fkIdType, minorKind);
				continue;
			}
			
			if(UserMsgDigestKindConstant.REMIND.equals(primaryKind)) {
				updateAllReadByUserAndKind(primaryKind, fkId, fkIdType, null);
				carRemindMsgService.updateAllReadByUser(fkId, fkIdType);
				continue;
			}
			if(UserMsgDigestKindConstant.MAINTENANCE.equals(primaryKind)) {
				updateAllReadByUserAndKind(primaryKind, fkId, fkIdType, null);
				carMaintenanceMsgService.updateAllReadByUser(fkId, fkIdType);
				continue;
			}
			if(UserMsgDigestKindConstant.CAR_RENEW.equals(primaryKind)) {
				updateAllReadByUserAndKind(primaryKind, fkId, fkIdType, null);
				carMaintenanceMsgService.updateAllReadByUser(fkId, fkIdType);
				continue;
			}
			if(UserMsgDigestKindConstant.CAR_EXPIRE_REMIND.equals(primaryKind)) {
				updateAllReadByUserAndKind(primaryKind, fkId, fkIdType, null);
				carMaintenanceMsgService.updateAllReadByUser(fkId, fkIdType);
				continue;
			}
			if(UserMsgDigestKindConstant.FEEDBACK.equals(primaryKind)) {
				updateAllReadByUserAndKind(primaryKind, fkId, fkIdType, null);
				carMaintenanceMsgService.updateAllReadByUser(fkId, fkIdType);
				continue;
			}
			if(UserMsgDigestKindConstant.ACTIVITY.equals(primaryKind)) {
				updateAllReadByUserAndKind(primaryKind, fkId, fkIdType, null);
				carMaintenanceMsgService.updateAllReadByUser(fkId, fkIdType);
				continue;
			}
		}
	}

	@Override
	public Integer updateReadAllNew(List<Integer> primaryKinds, Long fkId, Integer fkIdType, Integer minorKind) {
		int result=0;
		for(Integer primaryKind:primaryKinds) {
			if(UserMsgDigestKindConstant.REMIND.equals(primaryKind)) {
				result+=updateAllReadByUserAndKind(primaryKind, fkId, fkIdType, null);
				carRemindMsgService.updateAllReadByUser(fkId, fkIdType);
				continue;
			}
			if(UserMsgDigestKindConstant.MAINTENANCE.equals(primaryKind)) {
				result+=updateAllReadByUserAndKind(primaryKind, fkId, fkIdType, null);
				carMaintenanceMsgService.updateAllReadByUser(fkId, fkIdType);
				continue;
			}
			if(UserMsgDigestKindConstant.CAR_RENEW.equals(primaryKind)) {
				result+=updateAllReadByUserAndKind(primaryKind, fkId, fkIdType, null);
				carMaintenanceMsgService.updateAllReadByUser(fkId, fkIdType);
				continue;
			}
			if(UserMsgDigestKindConstant.CAR_EXPIRE_REMIND.equals(primaryKind)) {
				result+=updateAllReadByUserAndKind(primaryKind, fkId, fkIdType, null);
				carMaintenanceMsgService.updateAllReadByUser(fkId, fkIdType);
				continue;
			}
			if(UserMsgDigestKindConstant.FEEDBACK.equals(primaryKind)) {
				result+=updateAllReadByUserAndKind(primaryKind, fkId, fkIdType, null);
				carMaintenanceMsgService.updateAllReadByUser(fkId, fkIdType);
			}
			if(UserMsgDigestKindConstant.ACTIVITY.equals(primaryKind)) {
				result+=updateAllReadByUserAndKind(primaryKind, fkId, fkIdType, null);
			}
			if(UserMsgDigestKindConstant.BANDWIDTH_TRAFFIC_REMINDER.equals(primaryKind)) {
				result+=updateAllReadByUserAndKind(primaryKind, fkId, fkIdType, null);
			}
		}
		return result;
	}

	@Override
	public void updateRead(Long fkId, Integer fkIdType, String detailId) {
		// 分库以后，id处理
		Map<String, Object> params = new HashMap<>();
		params.put("fkId", fkId);
		params.put("fkIdType", fkIdType);
		params.put("detailId", detailId);
		userMsgDigestDao.updateReadByDetailId(params);
	}

	@Override
//	@Transactional
	public void deleteBatch(String ids, Map<Integer,String> kindAndIds, Long fkId, Integer fkIdType) {
		deleteByIdsBatch(ids, fkId, fkIdType);
		for(Map.Entry<Integer, String> entry:kindAndIds.entrySet()) {
			int primaryKind = entry.getKey();
			if(UserMsgDigestKindConstant.ALARM.equals(primaryKind)) {
				carAlarmService.deleteByIdsBatch(entry.getValue(), fkId, fkIdType);
				continue;
			}
			if(UserMsgDigestKindConstant.REMIND.equals(primaryKind)) {
				carRemindMsgService.deleteByIdsBatch(entry.getValue(), fkId, fkIdType);
				continue;
			}
			if(UserMsgDigestKindConstant.MAINTENANCE.equals(primaryKind)) {
				String entryValue = entry.getValue();
				if (StringUtil.isNotBlank(entryValue)) {
					List<String> idList = Arrays.asList(entry.getValue().split(","));
					List<List<String>> lists = ListUtils.subList(idList, 500);
					for (List<String> sub : lists) {
						carMaintenanceMsgService.removeByIds(sub, fkId, fkIdType);
					}
				}
			}
		}
	}
	
	@Override
	public void delete(String digestIds) {
		userMsgDigestDao.delete(digestIds);
	}
	
	@Override
//	@Transactional
	public void deleteAll(List<Integer> primaryKinds, Long fkId, Integer fkIdType, Boolean readFlag, Integer alarmType) {
		for(Integer primaryKind:primaryKinds) {
			if(UserMsgDigestKindConstant.ALARM.equals(primaryKind)) {
				deleteAllByUserAndKind(primaryKind, fkId, fkIdType, readFlag, alarmType);
				carAlarmService.deleteAllByUser(fkId, fkIdType, readFlag, alarmType);
			}
			
			if(UserMsgDigestKindConstant.REMIND.equals(primaryKind)) {
				deleteAllByUserAndKind(primaryKind, fkId, fkIdType, readFlag, null);
				carRemindMsgService.deleteAllByUser(fkId, fkIdType, readFlag);
			}
			if(UserMsgDigestKindConstant.MAINTENANCE.equals(primaryKind)) {
				deleteAllByUserAndKind(primaryKind, fkId, fkIdType, readFlag, null);
				carMaintenanceMsgService.deleteAll(fkId, fkIdType, readFlag);
			}
		}
	}

	@Override
	public void deleteByDetailId(DeleteByDetailIdDto deleteByDetailIdDto) {
		userMsgDigestDao.deleteByDetailId(deleteByDetailIdDto.getMaintainMsgId(), deleteByDetailIdDto.getFkId());
	}

	@Override
	public void deleteByDetailIds(List<String> detailIds, Long fkId, Integer fkIdType) {
		userMsgDigestDao.deleteByDetailIds(detailIds, fkId, fkIdType);
	}

    @Override
    public Integer pageCount(UserMsgDigestReq req) {
//		Map<String, Object> params = new HashMap<>();
//		params.put("userId", req.getUserId());
//		params.put("userType", req.getUserType());
//		params.put("readFlag", req.getReadFlag());
//		params.put("primaryKind", req.getPrimaryKind());
//		if (StringUtil.isNotBlank(req.getTitle())) {
//			params.put("title", req.getTitle());
//		}
		Map map = JSONObject.parseObject(JSONObject.toJSONString(req), HashMap.class);
		return userMsgDigestDao.pageCount(map);
    }

	@Override
	public List<UserMsgDigest> listByPage(UserMsgDigestReq req) {
		if(req.getFkId()==null||req.getFkIdType()==null) {
			return Collections.emptyList();
		}
//		Map<String, Object> params = new HashMap<>();
//		params.put("userId", req.getUserId());
//		params.put("userType", req.getUserType());
//		params.put("readFlag", req.getReadFlag());
//		params.put("primaryKind", req.getPrimaryKind());
//		params.put("rowCount", req.getRowCount());
//		params.put("rowIndex", req.getRowCount()*(req.getPageNO()-1));
//		if (StringUtil.isNotBlank(req.getTitle())) {
//			params.put("title", req.getTitle());
//		}
		Map map = JSONObject.parseObject(JSONObject.toJSONString(req), HashMap.class);
		return userMsgDigestDao.listByPage(map);
	}

}
