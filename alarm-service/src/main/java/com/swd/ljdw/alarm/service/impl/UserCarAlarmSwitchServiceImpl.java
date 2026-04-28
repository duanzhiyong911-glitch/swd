package com.swd.ljdw.alarm.service.impl;


import com.alibaba.fastjson.JSON;
import com.swd.ljdw.alarm.entity.po.UserCarAlarmSwitch;
import com.swd.ljdw.alarm.mapper.core.UserCarAlarmSwitchMapper;
import com.swd.ljdw.alarm.service.RedisService;
import com.swd.ljdw.alarm.service.UserCarAlarmSwitchService;
import com.swd.ljdw.alarm.util.BeanUtil;
import com.swd.ljdw.alarm.util.JacksonUtils;
import com.swd.ljdw.alarm.util.RedisUtils;
import com.swd.ljdw.api.pojo.multimedia.RemoteEventCenterToastConfigReq;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.CarAlarmConstant;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.VideoAlarmTypeEnum;
import com.swd.ljdw.commons.pojo.CarAlarmType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;


@Slf4j
@Service
public class UserCarAlarmSwitchServiceImpl implements UserCarAlarmSwitchService {
	
	@Autowired
	private RedisUtils redisUtils;
	
	@Autowired 
    private UserCarAlarmSwitchMapper userCarAlarmSwitchMapper;

	@Autowired
	private RedisService redisService;

	@PostConstruct
	public void init() {
		String userCarAlarmStr = (String) redisUtils.get(RedisConstant.REDIS_TABLE_USERCARALARM_INIT);
		if (StringUtils.isNotBlank(userCarAlarmStr)) {
			log.info("userCarAlarmSwitchs已初始化至Redis，无需再次初始化");
			return;
		}

		log.info("初始化userCarAlarmSwitchs至Redis====>start");

		redisUtils.set(RedisConstant.REDIS_TABLE_USERCARALARM_INIT, "1");
		long startId = 0L;
		for (; ; ) {
			List<UserCarAlarmSwitch> userCarAlarmSwitchList = userCarAlarmSwitchMapper.pageByStartId(startId, BatchLimitConstant.MAX_COUNT_3000);
			if (CollectionUtils.isEmpty(userCarAlarmSwitchList)) {
				break;
			}
			Map<String, Map<String, String>> userCarAlarmMap = new HashMap<>();
			for (UserCarAlarmSwitch userCarAlarmSwitch : userCarAlarmSwitchList) {
				String hashId = RedisConstant.getUserCarAlarmHashId(userCarAlarmSwitch.getFkIdType(), userCarAlarmSwitch.getFkId());
				Map<String, String> listMap = userCarAlarmMap.get(hashId);
				if (CollectionUtils.isEmpty(listMap)) {
					listMap = new HashMap<>();
					userCarAlarmMap.put(hashId, listMap);
				}
				listMap.put(userCarAlarmSwitch.getType() + "", JacksonUtils.getBeanToJson(userCarAlarmSwitch));
			}

			List<String> strings = userCarAlarmMap.keySet().stream().collect(Collectors.toList());
			List<Map<String, String>> values = userCarAlarmMap.values().stream().collect(Collectors.toList());
			redisUtils.hmset(strings, values);

			startId = userCarAlarmSwitchList.get(userCarAlarmSwitchList.size() - 1).getId();
			log.info("初始化userCarAlarmSwitchs至Redis====>Ing,数据量=" + userCarAlarmMap.size());
		}
		log.info("初始化userCarAlarmSwitchs至Redis====>End");
	}
	
	@Override
	public void insert(UserCarAlarmSwitch userCarAlarmSwitch) {
		userCarAlarmSwitchMapper.insert(userCarAlarmSwitch);
		String hashId = RedisConstant.getUserCarAlarmHashId(userCarAlarmSwitch.getFkIdType(), userCarAlarmSwitch.getFkId());
		// 获取pc开关
		UserCarAlarmSwitch before = getByFkIdAndType(userCarAlarmSwitch.getFkIdType(), userCarAlarmSwitch.getFkId(), userCarAlarmSwitch.getType());
		if (Objects.isNull(before)) {
			userCarAlarmSwitch.setIsPcOpen(true);
		} else {
			userCarAlarmSwitch.setIsPcOpen(Objects.isNull(before.getIsPcOpen()) || before.getIsPcOpen());
		}
		redisUtils.hset(hashId, userCarAlarmSwitch.getType()+"", JacksonUtils.getBeanToJson(userCarAlarmSwitch));
	}

	@Override
	public List<UserCarAlarmSwitch> getByUser(Integer fkIdType,Long fkId) {
		String hashId = RedisConstant.getUserCarAlarmHashId(fkIdType, fkId);
		List<UserCarAlarmSwitch> userCarAlarmSwitchList = getByHashId(hashId);
		if (!CollectionUtils.isEmpty(userCarAlarmSwitchList)) {
			return userCarAlarmSwitchList;
		}

		Map<String, Object> params = new HashMap<>();
		params.put("fkIdType", fkIdType);
		params.put("fkId", fkId);
		userCarAlarmSwitchList = userCarAlarmSwitchMapper.getByUser(params);
		Map<String, Object> carAlarmMap = new HashMap<>((int) (userCarAlarmSwitchList.size() / 0.75 + 1));
		for (UserCarAlarmSwitch userCarAlarmSwitch : userCarAlarmSwitchList) {
			carAlarmMap.put(userCarAlarmSwitch.getType() + "", JacksonUtils.getBeanToJson(userCarAlarmSwitch));
		}
		redisUtils.hmset(hashId, carAlarmMap);
		return userCarAlarmSwitchList;
	}

	@Override
	public List<UserCarAlarmSwitch> getVideoByUser(Integer fkIdType, Long fkId) {
		Map<String, Object> params = new HashMap<>();
		params.put("fkIdType", fkIdType);
		params.put("fkId", fkId);
		List<Integer> types = VideoAlarmTypeEnum.getVideoAlarmTypes();
		params.put("types", types);
		return userCarAlarmSwitchMapper.getVideoByUser(params);
	}
	
	/**
	 * 根据hashid查询数据
	 * @param hashId
	 * @return
	 */
	 private List<UserCarAlarmSwitch> getByHashId(String hashId){
		Map<String, UserCarAlarmSwitch> userCarAlarmSwitchMap = redisUtils.hmget(hashId, UserCarAlarmSwitch.class);
		return new ArrayList<>(userCarAlarmSwitchMap.values());
	}
	
	@Override
	public List<UserCarAlarmSwitch> getPushSwitchByUser(Integer fkIdType,Long fkId){
		//所有推送设置,国际化前台处理
		List<CarAlarmType> allConfigTypes = CarAlarmConstant.getAlarmTypes();
		List<UserCarAlarmSwitch> allSwitches = new ArrayList<>(allConfigTypes.size() + 1);
		//数据库用户告警开关
		List<UserCarAlarmSwitch> pushSwitchesDB = getByUser(fkIdType, fkId);
		Map<Integer, UserCarAlarmSwitch> pushSwitchMap = new HashMap<>((int)(pushSwitchesDB.size()/0.75) + 1);
		for (UserCarAlarmSwitch pushSwitchDB : pushSwitchesDB) {
			if (pushSwitchDB == null || pushSwitchDB.getType() == null) {
				continue;
			}
			pushSwitchMap.put(pushSwitchDB.getType(), pushSwitchDB);
		}
		for (CarAlarmType configType : allConfigTypes) {
			UserCarAlarmSwitch userCarAlarmSwitch;
			Integer alarmType = configType.getType();
			if (pushSwitchMap.containsKey(alarmType)) {
				userCarAlarmSwitch = pushSwitchMap.get(alarmType);
                if (Objects.isNull(userCarAlarmSwitch.getIsPcOpen())) {
					userCarAlarmSwitch.setIsPcOpen(true);
                }
				if (Objects.isNull(userCarAlarmSwitch.getIsOpen())) {
					userCarAlarmSwitch.setIsOpen(true);
				}
			} else {
				userCarAlarmSwitch = new UserCarAlarmSwitch();
				userCarAlarmSwitch.setIsOpen(true);
				userCarAlarmSwitch.setEmailOpen(false);
				userCarAlarmSwitch.setFinanceOpen(false);
				userCarAlarmSwitch.setType(alarmType);
				userCarAlarmSwitch.setFkId(fkId);
				userCarAlarmSwitch.setFkIdType(fkIdType);
				userCarAlarmSwitch.setIsPcOpen(true);
			}
			userCarAlarmSwitch.setName(configType.getName());
			allSwitches.add(userCarAlarmSwitch);
		}
		allSwitches.sort(Comparator.comparingInt(UserCarAlarmSwitch::getType));
		return allSwitches;
	}

	@Override
	public UserCarAlarmSwitch getByFkIdAndType(Integer fkIdType, Long fkId, Integer type) {
		String hashId = RedisConstant.getUserCarAlarmHashId(fkIdType, fkId);
		String userCarAlarmSwitchStr = redisUtils.hget(hashId, type+"");
		UserCarAlarmSwitch userCarAlarmSwich = null;
		if (Objects.nonNull(userCarAlarmSwitchStr)) {
			userCarAlarmSwich = JacksonUtils.getJsonToBean(userCarAlarmSwitchStr, UserCarAlarmSwitch.class);
			if (Objects.nonNull(userCarAlarmSwich)) {
				return userCarAlarmSwich;
			}
		}
		Map<String,Object> params=new HashMap<String,Object>();
		params.put("fkIdType", fkIdType);
		params.put("fkId", fkId);
		params.put("type", type);
		userCarAlarmSwich = userCarAlarmSwitchMapper.getByFkIdAndType(params);
        if (Objects.nonNull(userCarAlarmSwich)) {
			redisUtils.hset(hashId, type+"", JacksonUtils.getBeanToJson(userCarAlarmSwich));
        }
		return userCarAlarmSwich;
	}

	@Override
	public void update(UserCarAlarmSwitch userCarAlarmSwitch) {
		userCarAlarmSwitchMapper.update(userCarAlarmSwitch);
		String hashId = RedisConstant.getUserCarAlarmHashId(userCarAlarmSwitch.getFkIdType(), userCarAlarmSwitch.getFkId());
		// 获取pc开关
		UserCarAlarmSwitch before = getByFkIdAndType(userCarAlarmSwitch.getFkIdType(), userCarAlarmSwitch.getFkId(), userCarAlarmSwitch.getType());
		if (Objects.isNull(before)) {
			userCarAlarmSwitch.setIsPcOpen(true);
		} else {
			userCarAlarmSwitch.setIsPcOpen(Objects.isNull(before.getIsPcOpen()) || before.getIsPcOpen());
		}
		redisUtils.hset(hashId, userCarAlarmSwitch.getType() + "", JacksonUtils.getBeanToJson(userCarAlarmSwitch));
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void addOrUpdate(UserCarAlarmSwitch userCarAlarmSwitch) {
		Integer alarmType = userCarAlarmSwitch.getType();
		//合并报警类型，不需要合并的话就是自己本身
		List<Integer> alarmTypes = this.mergeAlarmTypes(alarmType);

		for (Integer type : alarmTypes) {
			/* 判断是否已经存在 */
			UserCarAlarmSwitch userCarAlarmSwitchDB = this.getByFkIdAndType(userCarAlarmSwitch.getFkIdType(), userCarAlarmSwitch.getFkId(), type);
			if (userCarAlarmSwitchDB != null) {
				userCarAlarmSwitchDB.setIsOpen(userCarAlarmSwitch.getIsOpen());
				update(userCarAlarmSwitchDB);
			} else {
				userCarAlarmSwitch.setType(type);
				insert(userCarAlarmSwitch);
			}
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void addOrUpdateBatch(Integer fkIdType, Long fkId, List<Integer> openTypes, List<Integer> closeTypes) {
		/**组建数据*/
		List<UserCarAlarmSwitch> userCarAlarmSwitchs=new ArrayList<>();
		for(Integer type:openTypes){
			userCarAlarmSwitchs.add(UserCarAlarmSwitch.builder()
										.fkIdType(fkIdType)
										.fkId(fkId)
										.type(type)
										.isOpen(true)
										.build());
		}
		for(Integer type:closeTypes){
			userCarAlarmSwitchs.add(UserCarAlarmSwitch.builder()
										.fkIdType(fkIdType)
										.fkId(fkId)
										.type(type)
										.isOpen(false)
										.build());
		}
		
		for(UserCarAlarmSwitch userCarAlarmSwitch:userCarAlarmSwitchs){
			UserCarAlarmSwitch userCarAlarmSwitchDB= getByFkIdAndType(fkIdType,fkId,userCarAlarmSwitch.getType());
			if(userCarAlarmSwitchDB==null){
				insert(userCarAlarmSwitch);
			}else{
				update(userCarAlarmSwitch);
			}
		}
	}

	@Override
	public void editPushSwitchByUserId(List<UserCarAlarmSwitch> pushSwitches) {
		fillOtherSwitches(pushSwitches);
		pushSwitches = pushSwitches.stream().filter(v -> Objects.nonNull(v.getType())).collect(Collectors.toList());
		if (CollectionUtils.isEmpty(pushSwitches)) {
			return;
		}
		for (UserCarAlarmSwitch pushSwitch : pushSwitches) {
			String hashId = RedisConstant.getUserCarAlarmHashId(pushSwitch.getFkIdType(), pushSwitch.getFkId());
			redisUtils.hset(hashId, pushSwitch.getType() + "", JacksonUtils.getBeanToJson(pushSwitch));
		}
		userCarAlarmSwitchMapper.insertOrUpdateBatch(pushSwitches);
	}

	private void fillOtherSwitches(List<UserCarAlarmSwitch> pushSwitches) {
		List<UserCarAlarmSwitch> otherSwitches = new ArrayList<>();
		for (UserCarAlarmSwitch pushSwitch : pushSwitches) {
			List<Integer> alarmTypes = this.mergeAlarmTypes(pushSwitch.getType());
			for (Integer alarmType : alarmTypes) {
				if (Objects.equals(pushSwitch.getType(), alarmType)) {
					continue;
				}
				UserCarAlarmSwitch otherTypeSwitch = BeanUtil.copyToEntity(pushSwitch, UserCarAlarmSwitch.class);
				otherTypeSwitch.setName(AlarmTypeConstant.getMergeAlarmType(alarmType));
				otherTypeSwitch.setType(alarmType);
				otherTypeSwitch.setIsOpen(pushSwitch.getIsOpen());
				otherTypeSwitch.setIsPcOpen(pushSwitch.getIsPcOpen());
				otherSwitches.add(otherTypeSwitch);
			}
		}
		pushSwitches.addAll(otherSwitches);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void deleteByUserId(long fkId){
		userCarAlarmSwitchMapper.deleteByUserId(fkId);
	}

	/**
	 * 合并报警类型
	 * @param type 告警类型
	 * @return alarmTypes
	 */
	@Override
	public List<Integer> mergeAlarmTypes(Integer type) {
		List<Integer> alarmTypes = new ArrayList<>();
		alarmTypes.add(type);
		if (AlarmTypeConstant.ALARM_TYPE_POWER_LACK.equals(type)) {
			//低电报警合并
			alarmTypes.add(AlarmTypeConstant.ALARM_TYPE_POWER_LACK_EX);
		}
		return alarmTypes;
	}

	@Override
	public void updateEventCenterToastConfig(TokenUser user, RemoteEventCenterToastConfigReq configReq) {
		List<UserCarAlarmSwitch> entities = buildUserCarAlarmSwitchEntities(user, configReq);
		userCarAlarmSwitchMapper.updateEventCenterToastConfig(entities);
	}

	private List<UserCarAlarmSwitch> buildUserCarAlarmSwitchEntities(TokenUser user, RemoteEventCenterToastConfigReq req) {
		return req.getAlarmConfigs().stream()
				.map(v -> UserCarAlarmSwitch.builder()
						.fkId(user.getUserId())
						.fkIdType(FkIdType.fromUserType(user.getUserType()))
						.type(v.getAlarmType())
						.isToastOpen(req.getIsToastOpen())
						.isToastVoiceOpen(req.getIsToastVoiceOpen())
						.isAlarmOpen(v.getIsAlarmOpen())
						.isVoiceOpen(v.getIsVoiceOpen())
						.build())
				.collect(Collectors.toList());
	}

	private UserCarAlarmSwitch getByEntAndType(Long entId, Integer type) {
		String hashId = RedisUtil.getEntCarAlarmHashId(entId);
		String userCarAlarmSwitchStr = redisService.get(hashId, type+"");
		UserCarAlarmSwitch userCarAlarmSwich = JSON.parseObject(userCarAlarmSwitchStr ,UserCarAlarmSwitch.class);
		if (userCarAlarmSwich !=null) {
			return userCarAlarmSwich;
		}
		Map<String,Object> params=new HashMap<String,Object>();
		params.put("entId", entId);
		params.put("type", type);
		userCarAlarmSwich = userCarAlarmSwitchMapper.getByEntId(params);
		String hashKey = RedisUtil.getEntCarAlarmHashId(entId);
		redisService.set(hashKey, type+"", JSON.toJSONString(userCarAlarmSwich));
		return userCarAlarmSwich;
	}

	public List<UserCarAlarmSwitch> getByEnt(Long userId) {

		String hashId = RedisUtil.getEntCarAlarmHashId( userId);
		List<UserCarAlarmSwitch> userCarAlarmSwitchList = getByHashId(hashId);
		if (userCarAlarmSwitchList != null && userCarAlarmSwitchList.size() > 0) {
			return userCarAlarmSwitchList;
		}

		Map<String, Object> params = new HashMap<String, Object>();
		params.put("entId", userId);
		List<UserCarAlarmSwitch> userCarAlramList = userCarAlarmSwitchMapper.getByEntIdList(params);
		Map<String, String> carAlarmMap = new HashMap<>((int) (userCarAlramList.size() / 0.75 + 1));
		for (UserCarAlarmSwitch userCarAlramSwitch : userCarAlramList) {
			carAlarmMap.put(userCarAlramSwitch.getType() + "", JSON.toJSONString(userCarAlramSwitch));
		}
		redisService.setAll(hashId, carAlarmMap);
		//R U serious ?
//		return userCarAlarmSwitchDao.getByUser(params);
		return userCarAlramList;
	}
}