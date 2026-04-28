package com.swd.ljdw.general.rocketmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.general.convertor.GeoKeyClientLogConvertor;
import com.swd.ljdw.general.entity.dto.mq.GeoKeyClientLogDto;
import com.swd.ljdw.general.entity.po.GeoKeyClientLog;
import com.swd.ljdw.general.service.GeoKeyClientLogService;
import com.swd.ljdw.general.util.JacksonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Objects;
import java.util.Optional;

@Component
@Slf4j
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_GEO_KEY_CLIENT_LOG, consumerGroup = RocketMQConstant.GROUP_GEO_KEY_CLIENT_LOG)
public class ListenerGeoKeyClientLog implements RocketMQListener<String> {
    @Autowired
    private GeoKeyClientLogService geoKeyClientLogService;

    @Override
    public void onMessage(String respMsg) {
        try {
            log.info("保存geoKey客户端日志 {}", respMsg);
            JSONObject msgJson = JSON.parseObject(respMsg);
            Optional<JSONObject> data = Optional.ofNullable(msgJson.getJSONObject("data"));
            if (data.isPresent()) {
                GeoKeyClientLogDto dto = JacksonUtils.getJsonToBean(data.get().toJSONString(), GeoKeyClientLogDto.class);
                if(Objects.isNull(dto)){
                    return;
                }
                GeoKeyClientLog geoKeyClientLog = GeoKeyClientLogConvertor.INSTANCE.fromDto(dto);
                geoKeyClientLogService.insertBatch(Collections.singletonList(geoKeyClientLog));
            }
        } catch (Exception ex) {
            log.error("保存geoKey客户端日志失败", ex);
        }

    }
}
