package com.swd.ljdw.general.rocketmq;

import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.general.convertor.GeoKeyReqLogConvertor;
import com.swd.ljdw.general.entity.dto.mq.GeoKeyReqLogDto;
import com.swd.ljdw.general.service.GeoKeyReqLogService;
import com.swd.ljdw.general.util.JacksonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 异步处理续费记录
 * @author: saiuna
 * @Date: 2020/12/2  16:20
 */
@Component
@Slf4j
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_GEO_KEY_REQ_LOG, consumerGroup = RocketMQConstant.GROUP_GEO_KEY_REQ_LOG)
public class ListenerGeoKeyReqLog implements RocketMQListener<String> {
	@Autowired
	private GeoKeyReqLogService geoKeyReqLogService;

	public void onMessage(String respMsg) {
		try {
			log.info("保存geoKey请求日志 {}", respMsg);
			Map<String, Object> jsonToMap = JacksonUtils.getJsonToMap(respMsg, String.class, Object.class);
			String geoKeyReqLog = JacksonUtils.getBeanToJson(jsonToMap.get("data"));
			GeoKeyReqLogDto dto = JacksonUtils.getJsonToBean(geoKeyReqLog, GeoKeyReqLogDto.class);
			geoKeyReqLogService.insert(GeoKeyReqLogConvertor.INSTANCE.fromDto(dto));
		} catch (Exception ex) {
			log.error("保存geoKey请求日志失败", ex);
		}
	}
	
}
