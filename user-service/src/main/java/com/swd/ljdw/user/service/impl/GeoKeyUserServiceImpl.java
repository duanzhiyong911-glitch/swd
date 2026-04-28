package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.mapper.core.GeoKeyUserDao;
import com.swd.ljdw.user.entity.pojo.GeoKeyUser;
import com.swd.ljdw.user.service.GeoKeyUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service("geoKeyUserService")
public class GeoKeyUserServiceImpl implements GeoKeyUserService {
	@Autowired
	private GeoKeyUserDao geoKeyUserDao;

	@Override
	public void insert(GeoKeyUser geoKeyUser) {
		String utcNowTime = DateTimeUtil.getUTCNowTime();
		geoKeyUser.setBoundTime(utcNowTime);
		geoKeyUser.setUpdateTime(utcNowTime);
		geoKeyUserDao.insert(geoKeyUser);
	}

	@Override
	public GeoKeyUser getIsBound(Integer fkIdType, Long fkId, Integer geoKeyId) {
		Map<String, Object> params = new HashMap<>();
		params.put("fkIdType", fkIdType);
		params.put("fkId", fkId);
		params.put("geoKeyId", geoKeyId);
		return geoKeyUserDao.getIsBound(params);
	}

	@Override
	public void del(Integer fkIdType, Long fkId, Integer geoKeyId) {
		Map<String, Object> params = new HashMap<>();
		params.put("fkIdType", fkIdType);
		params.put("fkId", fkId);
		params.put("geoKeyId", geoKeyId);
		geoKeyUserDao.del(params);
	}

	@Override
	public Integer queryByPageCount(Integer geoKeyId) {
		Map<String, Object> params = new HashMap<>();
		params.put("geoKeyId", geoKeyId);
		return geoKeyUserDao.queryByPageCount(params);
	}

	@Override
	public List<GeoKeyUser> queryByPage(Integer geoKeyId, Integer rowCount, Integer pageNO) {
		Map<String, Object> params = new HashMap<>();
		params.put("geoKeyId", geoKeyId);
		params.put("rowCount", rowCount);
		params.put("rowIndex", rowCount * (pageNO - 1));
		return geoKeyUserDao.queryByPage(params);
	}

	@Override
	public List<GeoKeyUser> queryByUserId(Long fkId) {
		Map<String, Object> params = new HashMap<>();
		params.put("fkId", fkId);
		return geoKeyUserDao.queryByUserId(params);
	}

	@Override
	public List<GeoKeyUser> queryByUserIds(List<Long> fkIds) {
		return geoKeyUserDao.queryByUserIds(fkIds);
	}

	@Override
	public void update(GeoKeyUser params) {
		params.setUpdateTime(DateTimeUtil.getUTCNowTime());
		geoKeyUserDao.update(params);
	}

	/**
	 * 是否存在
	 * @param  
	 * @return 
	 * @Author: saiuna
	 * @date 2020/11/4 16:45 
	 */
    @Override
    public GeoKeyUser selectOne(GeoKeyUser geoKeyUser) {
        return geoKeyUserDao.selectOne(geoKeyUser);
    }

}