package com.swd.ljdw.alarm.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.alarm.config.AccChangeLogImeis;
import com.swd.ljdw.alarm.constant.LocationEumDef;
import com.swd.ljdw.alarm.entity.dto.cache.AccHistory;
import com.swd.ljdw.alarm.entity.dto.mq.CarInfoChangeMsgDto;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.service.AccHistoryService;
import com.swd.ljdw.alarm.service.MQProducer;
import com.swd.ljdw.alarm.service.TerminalCacheService;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import com.swd.ljdw.alarm.util.RedisUtils;
import com.swd.ljdw.commons.constant.CarInfoConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
public class AccHistoryServiceImpl implements AccHistoryService {
	@Autowired
	private RedisUtils redisUtils;
	@Autowired
	private TerminalCacheService terminalCacheService;
	@Autowired
	private MQProducer mqProducer;
	@Autowired
	private AccChangeLogImeis accChangeLogImeis;
	@Override
	public void addHisAcc(PositionDto prePosition, PositionDto position) {
		List<String> logImeis = accChangeLogImeis.getImeis();

		//没有ACC信息，直接退出
		if (!position.getExDataMap().containsKey(LocationEumDef.Ext_Acc_Status)
				|| StringUtils.isBlank(position.getExDataMap().get(LocationEumDef.Ext_Acc_Status))) {
			return;
		}

		String imei = position.getImei();

		//状态包和定位包都可能包含ACC状态，状态包无时间，用当前时间；定位包使用定位时间
		String accChangeTime = position.getTerStatusFlag() ? DateTimeUtil.getUTCNowTime() : position.getPointDt();
		log.debug("imei={},accChangeTime={},pointDt={}", imei, accChangeTime,position.getPointDt());

		String accCurStatus = position.getExDataMap().get(LocationEumDef.Ext_Acc_Status); //当前ACC状态

		String value = terminalCacheService.getLatestAccTime(imei);
		if (StringUtils.isBlank(value)) {
			if (logImeis!=null && logImeis.contains(imei)){
				log.info("redis没有acc时间时，更新ACC状态时间，imei={},accChangeTime={}", imei, accChangeTime);
			}
			terminalCacheService.updateLatestAccTime(imei, accChangeTime, accCurStatus);
			return;
		}

		String accPreStatus = value.split(",")[1];
		String accPreTime = value.split(",")[0];
		log.debug("redis存储的acc时间，imei={},accPreTime={}", imei, accPreTime);

		//第一次定位，直接返回
		if (prePosition == null) {
			log.debug("初次定位，更新ACC状态时间，imei={},accChangeTime={}", imei, accChangeTime);
			return;
		}

		//非第一次定位
		if (accPreStatus.equals(accCurStatus)) {
			log.debug("ACC状态无改变，imei={},accPreStatus={},accCurStatus={}", imei, accPreStatus, accCurStatus);
			return;
		}



		int intervalSec = DateTimeUtil.diffSeconds(accChangeTime, accPreTime);

		// 2021-12-06 多线程下存在并发问题暂时不存<0的数据，后续修改方向：每个imei顺序单线程消费
		if(intervalSec > 0){
			terminalCacheService.updateLatestAccTime(imei, accChangeTime, accCurStatus);

			AccHistory accHis = new AccHistory();
			accHis.setImei(position.getImei());
			accHis.setPointDt(accChangeTime);//上一个acc状态的结束时间
			accHis.setLat(position.getLat());
			accHis.setLon(position.getLon());
			accHis.setState(Integer.parseInt(accPreStatus));
			accHis.setRemark("");
			accHis.setTime(intervalSec);
			redisUtils.lSet(RedisConstant.ACC_HIS_CACHE, JSONObject.toJSONString(accHis));
			if (logImeis!=null && logImeis.contains(imei)){
				log.info("accTime<0,curPos={},prePos={},accRedis={}", JSONObject.toJSONString(position), JSONObject.toJSONString(prePosition), value);
			}
			if (Objects.equals(accCurStatus, Objects.toString(LocationEumDef.Ext_Acc_Off))) {
				// ACC由开变更为关
				CarInfoChangeMsgDto carInfoChangeMsg = new CarInfoChangeMsgDto(imei, CarInfoConstant.ACC, Objects.toString(LocationEumDef.Acc_On_Stop), accCurStatus, LocalDateTime.parse(accChangeTime, DateTimeUtil.FULL_DATE_TIME_FORMATTER));
				mqProducer.sendDelayAccOffMsg(carInfoChangeMsg);
			}
		}

	}
}
