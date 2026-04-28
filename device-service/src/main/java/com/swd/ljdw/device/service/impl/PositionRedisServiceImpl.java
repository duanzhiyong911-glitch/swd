package com.swd.ljdw.device.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.entity.pojo.Position;
import com.swd.ljdw.device.service.PositionRedisService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.util.RedisUtil;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service("positionRedisService")  
public class PositionRedisServiceImpl implements PositionRedisService {

	@Autowired
	private RedisService redisService;
	
	@Override
	public Position getPrePosition(String imei) {
		String prePosStr = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_LAST_POS);
		if(StringUtil.isBlank(prePosStr)) {
			return null;
		}
		Position pos = JSONObject.parseObject(prePosStr, Position.class);
		try {
			Long longTime = Long.parseLong(pos.getPointDt());
			pos.setPointDt(DateTimeUtil.getUTCNowTime(longTime));
		} catch (Exception e) {
			log.error("前一次定位解析异常删除定位:"+pos, e);
			redisService.del(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_LAST_POS);
			return null;
		}
		return pos;
	}
	
}
