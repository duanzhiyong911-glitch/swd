package com.swd.ljdw.device.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.entity.po.CarRemind;
import com.swd.ljdw.device.entity.po.CarRemindPushRule;
import com.swd.ljdw.device.mapper.core.CarRemindDao;
import com.swd.ljdw.device.service.CarRemindPushRuleService;
import com.swd.ljdw.device.service.CarRemindService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service("carRemindService")
public class CarRemindServiceImpl implements CarRemindService {
	@Autowired
	CarRemindDao carRemindDao;
	@Autowired
	CarRemindPushRuleService carRemindPushRuleService;

	@Override
	public List<CarRemind> listByCarId(Long carId) {
		return carRemindDao.listByCarId(carId);
	}
	
	@Override
	public JSONObject listCarRemindByCarId(Long carId) {
		List<CarRemind> carReminds = carRemindDao.listByCarId(carId);
		CarRemindPushRule pushRule = carRemindPushRuleService.getByCarId(carId);
		
		JSONObject jsObject = new JSONObject();
		jsObject.put("carReminds", carReminds);
		jsObject.put("pushRule", pushRule);

		return jsObject;
	}
	
	@Override
	public CarRemind getById(Long carRemindId) {
		if(carRemindId==null) {
			return null;
		}
		return carRemindDao.getById(carRemindId);
	}

	@Override
	public Integer updateById(CarRemind carRemind) {
		return carRemindDao.updateById(carRemind);
	}

	@Override
	public Integer deleteById(Long carRemindId) {
		return carRemindDao.deleteById(carRemindId);
	}

	@Override
	public Integer deleteByIdsBatch(String carRemindIds) {
		Map<String,Object> params = new HashMap<>();
		params.put("carRemindIds", carRemindIds);
		return carRemindDao.deleteByIdsBatch(params);
	}


	@Override
	public Integer insert(CarRemind carRemind) {
		return carRemindDao.insert(carRemind);
	}

	@Override
	public Integer editCarRemind(CarRemind remind) {
		if (remind == null) {
			return 0;
		}

		CarRemind carRemindDB = getById(remind.getCarRemindId());
		if (carRemindDB == null) {
			remind.setCreateTime(DateTimeUtil.getUTCNowTime());
			remind.setUpdateTime(DateTimeUtil.getUTCNowTime());
			insert(remind);
		} else {
//			carRemindDB.setRemindTime(carRemindDB.getRemindTime().substring(0,19));
			if(carRemindDB.equals(remind)) {
				return 1;
			}
			Long remindTimeDB = DateTimeUtil.StringToDateTime(carRemindDB.getRemindTime()).getTime();
			Long remindTime = DateTimeUtil.StringToDateTime(remind.getRemindTime()).getTime();
			Long remindTimeNow = DateTimeUtil.StringToDateTime(DateTimeUtil.getUTCNowTime()).getTime();

//			BeanUtils.copyProperties(remind, carRemindDB, BeanUtil.getNullPropertyNames(remind));
			//修改过时间，且修改后的时间大于当前时间；等价于新的提醒
			if(!remindTime.equals(remindTimeDB) &&(remindTime-remindTimeNow)>0) {
				remind.setOldRemindTime(null);
			}
			remind.setUpdateTime(DateTimeUtil.getUTCNowTime());
			updateById(remind);
		}
		return 1;
	}

	@Override
	@Transactional
	public Integer editCarRemindBatch(List<CarRemind> carReminds) {
		if(carReminds==null||carReminds.size()==0) {
			return 0;
		}
		for(CarRemind remind:carReminds) {
			editCarRemind(remind);
		}
		return carReminds.size();
	}

	@Override
	@Transactional
	public void editCarRemindBatch(List<CarRemind> carReminds, CarRemindPushRule carRemindPushRule) {
		if(carReminds!=null&&carReminds.size()>0) {
			for(CarRemind remind:carReminds) {
				editCarRemind(remind);
			}
		}
		if(carRemindPushRule!=null) {
			carRemindPushRuleService.edit(carRemindPushRule);
		}
	}

	@Override
	public List<CarRemind> listRemindByDayInterval(Boolean firstFlag, Boolean lastFlag, Integer preDayInterval, Integer dayInterval, Integer offsetMin) {
		Map<String,Object> params = new HashMap<>();

		String remindTimeEnd = DateTimeUtil.getUTCTime(DateTimeUtil.addDays(dayInterval));
		String remindTimeStart = DateTimeUtil.add(remindTimeEnd, offsetMin, Calendar.MINUTE);
		if(firstFlag) {
			params.put("index", 0);
			params.put("remindTimeStart", remindTimeStart);
			params.put("remindTimeEnd", remindTimeEnd);
			return carRemindDao.listRemindByDayInterval(params);
		}

		String oldRemindTimeEnd = DateTimeUtil.getUTCTime(DateTimeUtil.addDays(preDayInterval));
		String oldRemindTimeStart = DateTimeUtil.add(oldRemindTimeEnd, offsetMin, Calendar.MINUTE);

		params.put("index", 1);
		params.put("oldRemindTimeStart", oldRemindTimeStart);
		params.put("oldRemindTimeEnd", oldRemindTimeEnd);
		params.put("remindTimeStart", remindTimeStart);
		params.put("remindTimeEnd", remindTimeEnd);
		return carRemindDao.listRemindByDayInterval(params);
	}

	@Override
	public Integer updateOldRemindTimeById(CarRemind carRemind) {
		Map<String,Object> params = new HashMap<>();
		params.put("carRemindId", carRemind.getCarRemindId());
		params.put("oldRemindTime", carRemind.getOldRemindTime());
		return carRemindDao.updateOldRemindTimeById(params);
	}

}
