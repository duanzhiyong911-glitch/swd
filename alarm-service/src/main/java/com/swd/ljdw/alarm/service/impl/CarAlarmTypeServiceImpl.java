package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.entity.po.CarAlarmType;
import com.swd.ljdw.alarm.mapper.core.CarAlarmTypeMapper;
import com.swd.ljdw.alarm.service.CarAlarmTypeService;
import com.swd.ljdw.alarm.service.LanguageTransService;
import com.swd.ljdw.alarm.util.AlarmUtil;
import com.swd.ljdw.commons.constant.LangConstant;
import com.swd.ljdw.commons.enums.AlarmTypeTranslate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service("carAlarmTypeService")  
public class CarAlarmTypeServiceImpl implements CarAlarmTypeService {
	@Autowired 
    private CarAlarmTypeMapper carAlarmTypeMapper;
	@Autowired
	private LanguageTransService languageTransService;

	@Override
	public List<CarAlarmType> getAll() {
		return carAlarmTypeMapper.getAll();
	}

	@Override
	public String transAlarmType(Integer alarmType, String lang) {
		lang = LangConstant.getTransLanCode(lang);
		Integer transCode = AlarmTypeTranslate.getTransCodeByType(alarmType);
		return languageTransService.translate(AlarmTypeTranslate.TRANS_TYPE, transCode, lang);
	}

	@Override
	public String transAlarmType(String alarmTypeStr, String lang) {
		Map<Integer, String> parse = AlarmUtil.parse(alarmTypeStr);

		Optional<Map<Integer, String>> optionMap = Optional.ofNullable(parse);
		Set<Integer> keys = optionMap.map(Map::keySet).orElse(Collections.emptySet());

		StringJoiner alarmTypeResStr = new StringJoiner(",");
		keys.forEach(type-> alarmTypeResStr.add(transAlarmType(type, lang)));
		return alarmTypeResStr.toString();
	}

}  