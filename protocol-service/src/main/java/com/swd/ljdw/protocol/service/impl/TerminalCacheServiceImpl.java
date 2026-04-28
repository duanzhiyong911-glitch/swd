package com.swd.ljdw.protocol.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.swd.ljdw.protocol.constant.EhcacheConstant;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.service.EhcacheService;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.service.TerminalCacheService;
import com.swd.ljdw.protocol.util.DateTimeUtil;
import com.swd.ljdw.protocol.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service("terminalCacheService")  
public class TerminalCacheServiceImpl implements TerminalCacheService {

	@Autowired
	private RedisService redisService;
	@Autowired
	private EhcacheService ehcacheService;

	@Override
	public Date getActiveTimeByImei(String imei) {
		String key = RedisConstant.TERMINAL_IMEI_HEAD+imei+ EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_ACTIVE_TIME;
		Object obj = ehcacheService.get(key);
		if(obj!=null) {
			return (Date) obj;
		}
		String activeTimeStr = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_ACTIVE_TIME);
		if (Objects.isNull(activeTimeStr)) {
			return null;
		}
		Date date = DateTimeUtil.stringToDateTime(activeTimeStr);
		ehcacheService.put(key, date);
		return date;
	}

	@Override
	public Terminal getTypeByImei(String imei) {
		String ehKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_TYPE;
		Object obj = ehcacheService.get(ehKey);
		if(obj!=null) {
			return (Terminal)obj;
		}
		String type = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD+imei,RedisConstant.REDIS_TER_TYPE);
		if(StringUtil.isBlank(type)) {
			return null;
		}
		String[] types = type.split(",");
		Terminal terminal = new Terminal();
		terminal.setImei(imei);
		terminal.setMachineTypeId(Integer.parseInt(types[0]));
		terminal.setWireless(Integer.parseInt(types[1])==1?true:false);
		ehcacheService.put(ehKey, terminal);
		return terminal;
	}

	@Override
	public List<String> getExcludeCellIds(String imei) {
		String cellIds = redisService.get(RedisConstant.EXCLUDE_CELL_ID, imei);
		if (StringUtil.isBlank(cellIds)) {
			return null;
		}
		return JSONArray.parseArray(cellIds, String.class);
	}
}
