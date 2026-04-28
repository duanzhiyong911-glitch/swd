package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.constant.UserMsgDigestKindConstant;
import com.swd.ljdw.alarm.entity.po.UserMsgDigest;
import com.swd.ljdw.alarm.service.CarAlarmService;
import com.swd.ljdw.alarm.service.DeviceService;
import com.swd.ljdw.alarm.service.UserMsgDigestService;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.alarm.util.ListUtils;
import com.swd.ljdw.alarm.util.StringUtil;
import com.swd.ljdw.commons.constant.FkIdType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @author admin
 */
@Slf4j
@Service("userMsgDigestService")
public class UserMsgDigestServiceImpl implements UserMsgDigestService {
	
	@Autowired
	private CarAlarmService carAlarmService;
	@Autowired
	private DeviceService deviceService;
	@Autowired
	private UserService userService;

	@Override
	public List<UserMsgDigest> listByDetailIds(String detailIds, Long userId, Integer userType) {
		List<String> idList = Arrays.asList(detailIds.split(","));
		if(idList.isEmpty()) {
			return new ArrayList<>();
		}
		return userService.listByDetailIds(detailIds, userId, userType);
	}

	@Override
	public Integer insert(UserMsgDigest userMsgDigest) {
		return userService.insert(userMsgDigest);
	}

	@Override
	public Integer insertBatch(List<UserMsgDigest> userMsgDigests) {
		return userService.insertBatch(userMsgDigests);
	}

	private List<String> getIdList(String ids){
		if(StringUtil.isBlank(ids)){
			return new ArrayList<>();
		}

		String[] params=ids.trim().split(",");
		List<String> resultList= new ArrayList<>();
		for(String parm:params){
			resultList.add(parm);
		}

		return resultList;
	}
	@Override
	public Integer updateReadByIdsBatch(String ids, Long userId, Integer userType) {
		if(userId==null||userType==null) {
			return 0;
		}
		return userService.updateReadByIdsBatch(ids, userId, userType);
	}
	

	@Override
	public Integer deleteByIdsBatch(String ids, Long userId, Integer userType) {
		return userService.deleteByIdsBatch(ids, userId, userType);
	}

	@Override
	public Integer deleteAllByUserAndKind(Integer primaryKind, Long userId, Integer userType, Boolean readFlag, Integer minorKind) {
		return userService.deleteAllByUserAndKind(primaryKind, userId, userType, readFlag, minorKind);
	}
	
	@Override
//	@Transactional
	public void updateReadBatch(String ids, Map<Integer,String> kindAndIds, Long userId, Integer userType) {
		updateReadByIdsBatch(ids, userId, userType);
		for(Map.Entry<Integer, String> entry:kindAndIds.entrySet()) {
			int primaryKind = entry.getKey();
			String kindIds = entry.getValue();
			List<String> idList = Arrays.asList(kindIds.split(","));
			List<List<String>> lists = ListUtils.subList(idList, 1000);
			for (List<String> sub : lists) {
				if(UserMsgDigestKindConstant.ALARM.equals(primaryKind)) {
					carAlarmService.updateReadByIdsBatch(sub, userId, FkIdType.fromUserType(userType));
					continue;
				}
				if(UserMsgDigestKindConstant.REMIND.equals(primaryKind)) {
					deviceService.updateCarRemindMsgReadByIdsBatch(sub, userId, userType);
					continue;
				}
				if(UserMsgDigestKindConstant.MAINTENANCE.equals(primaryKind)) {
					deviceService.updateReadByIdsBatch(sub, userId, userType);
				}
			}
		}
		
	}

	@Override
//	@Transactional
	public void deleteBatch(String ids, Map<Integer,String> kindAndIds, Long userId, Integer userType) {
		deleteByIdsBatch(ids, userId, userType);
		for(Map.Entry<Integer, String> entry:kindAndIds.entrySet()) {
			int primaryKind = entry.getKey();
			if(UserMsgDigestKindConstant.ALARM.equals(primaryKind)) {
				String[] kindAndIdArray = entry.getValue().split(",");
				carAlarmService.deleteByIdsBatch(Arrays.asList(kindAndIdArray), userId, FkIdType.fromUserType(userType));
				continue;
			}
			if(UserMsgDigestKindConstant.REMIND.equals(primaryKind)) {
				//todo 用户层级改造未确定
				deviceService.deleteByIdsBatch(entry.getValue(), userId, userType);
				continue;
			}
			if(UserMsgDigestKindConstant.MAINTENANCE.equals(primaryKind)) {
				//todo 用户层级改造未确定
				String entryValue = entry.getValue();
				if (StringUtil.isNotBlank(entryValue)) {
					List<String> idList = Arrays.asList(entry.getValue().split(","));
					List<List<String>> lists = ListUtils.subList(idList, 500);
					for (List<String> sub : lists) {
						deviceService.removeCarMaintenanceByIds(sub, userId, userType);
					}
				}
			}
		}
	}
	
	@Override
	public void delete(String digestIds) {
		userService.delete(digestIds);
	}
	
	@Override
//	@Transactional
	public void deleteAll(List<Integer> primaryKinds, Long objectId, Integer objectType, Boolean readFlag, Integer alarmType) {
		for(Integer primaryKind:primaryKinds) {
			if(UserMsgDigestKindConstant.ALARM.equals(primaryKind)) {
				deleteAllByUserAndKind(primaryKind, objectId, objectType, readFlag, alarmType);
				carAlarmService.deleteAllByUser(objectId, objectType, readFlag, alarmType);
			}
			if(UserMsgDigestKindConstant.REMIND.equals(primaryKind)) {
				//todo 车辆提醒未改造
				deleteAllByUserAndKind(primaryKind, objectId, objectType, readFlag, null);
				deviceService.deleteAllByUser(objectId, objectType, readFlag);
			}
			if(UserMsgDigestKindConstant.MAINTENANCE.equals(primaryKind)) {
				//todo 车辆保养信息未改造
				deleteAllByUserAndKind(primaryKind, objectId, objectType, readFlag, null);
				deviceService.deleteAllMaintenanceMsg(objectId, objectType, readFlag);
			}
		}
	}
}
