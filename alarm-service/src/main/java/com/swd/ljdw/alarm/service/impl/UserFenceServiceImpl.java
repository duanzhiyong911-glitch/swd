package com.swd.ljdw.alarm.service.impl;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.alarm.entity.po.UserFence;
import com.swd.ljdw.alarm.mapper.core.UserFenceMapper;
import com.swd.ljdw.alarm.service.MQProducer;
import com.swd.ljdw.alarm.service.UserFenceService;
import com.swd.ljdw.alarm.util.RedisUtils;
import com.swd.ljdw.commons.constant.RedisConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service("userFenceService")  
public class UserFenceServiceImpl implements UserFenceService {
	@Autowired 
    private UserFenceMapper userFenceMapper;
	@Autowired 
	private MQProducer mQProducer;
	@Autowired 
	private RedisUtils redisUtils;

	@Override
	public Integer insert(UserFence userFence) {
		return userFenceMapper.insert(userFence);
	}

	@Override
	public List<UserFence> getByUserId(Long userId) {
		return userFenceMapper.getByUserId(userId);
	}

	@Override
	public UserFence getById(Integer userFenceId) {
		return userFenceMapper.getById(userFenceId);
	}

	@Override
	public void update(UserFence userFence) {
		userFenceMapper.update(userFence);
	}

	@Override
	public void del(Integer userFenceId) {
		userFenceMapper.del(userFenceId);
	}

	@Override
	public Integer queryByUserIdPageCount(Long userId) {
		Map<String,Object> params=new HashMap<String,Object>();
		params.put("userId", userId);
		
		return userFenceMapper.queryByUserIdPageCount(params);
	}

	@Override
	public List<UserFence> queryByUserIdPage(Long userId, Integer rowCount, Integer pageNO) {
		Map<String,Object> params=new HashMap<String,Object>();
		params.put("userId", userId);
		params.put("rowCount", rowCount);
		params.put("rowIndex", rowCount*(pageNO-1));
		
		return userFenceMapper.queryByUserIdPage(params);
	}

	@Override
	@Transactional
	public Integer insertAndSyn(UserFence userFence) {
		insert(userFence);
		/**同步到redis*/
		redisUtils.hset(RedisConstant.REDIS_TER_USERFENCE+userFence.getUserId(),String.valueOf(userFence.getUserFenceId()), JSON.toJSONString(userFence));
		
		return userFence.getUserFenceId();
	}

	@Override
	@Transactional
	public void updateAndSyn(UserFence userFence) {
		update(userFence);
		
		/**同步到redis*/
		redisUtils.hset(RedisConstant.REDIS_TER_USERFENCE+userFence.getUserId(),String.valueOf(userFence.getUserFenceId()), JSON.toJSONString(userFence));

	}

	@Override
	@Transactional
	public void delAndSyn(Integer userFenceId) {
		/**查询数据库中数据*/
		UserFence userFenceDB=getById(userFenceId);
		
		del(userFenceId);
		
		/**同步到redis*/
		redisUtils.del(RedisConstant.REDIS_TER_USERFENCE+userFenceDB.getUserId(), String.valueOf(userFenceId));

	}

}  