package com.swd.ljdw.location.elasticjob.handler;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.location.constant.JcwlImeiMapping;
import com.swd.ljdw.location.entity.dto.comsumer.GwPosition;
import com.swd.ljdw.location.entity.po.GenPosition;
import com.swd.ljdw.location.feign.dto.MqMsg;
import com.swd.ljdw.location.service.GenPositionService;
import com.swd.ljdw.location.service.RedisService;
import com.swd.ljdw.location.service.mq.MQProducer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Description GenPostitionHandler
 * @Author wangyi
 * @Date 2024-12-12
 */
@Component
@Slf4j
public class GenPostitionHandler {

    public static final long START_IMEI = 869340078900000L;

    @Autowired
    private GenPositionService genpositionService;

    @Autowired
    private MQProducer mqProducer;

    @Autowired
    private RedisService redisService;

    public void genJcwlPosition() throws ParseException {
        // 杰出物联上传了10月份上半月（16天）的数据，模拟的时候每半个月一个轮回
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        String endTime = getJcwlSearchBaseTime(utcNowTime);
        Date date = DateTimeUtil.parseString(endTime);
        // 定时任务是10s一次，为了防止没有秒数相同的数据，每次往前翻10s，有多个点位就取最后一个
        String startTime = DateTimeUtil.DateTimeToString(DateUtils.addSeconds(date, -10));
        List<GenPosition> genPositions = genpositionService.getByStartTimeAndEndTime(startTime, endTime);
        if (CollectionUtils.isEmpty(genPositions)) {
            return;
        }
        genPositions = filterPosition(genPositions);

        for (GenPosition genPosition : genPositions) {
            GwPosition mqPos = genpositionService.toMqPos(genPosition, DateUtil.parseDateTime(utcNowTime).toJdkDate());
            // 获取映射的假设备
            List<String> mappingImeis = getMappingImei(mqPos.getImei());
            for (String mappingImei : mappingImeis) {
                mqPos.setImei(mappingImei);
                MqMsg<GwPosition> mqMsg = new MqMsg<>();
                mqMsg.setMsgId(100);
                mqMsg.setData(mqPos);
                String msg = JSON.toJSONString(mqMsg);
                mqProducer.send(RocketMQConstant.TOPIC_GATEWAY_POSITION, msg);
                String key = "ter." + mappingImei;
                String pointDt = mqPos.getPointDt();
                DateTime dateTime1 = DateUtil.parseDateTime(pointDt);
                Long longTime = dateTime1.getTime() + 8 * 60 * 60 * 1000;
                if (mqPos.getSpeed() > 5) {
                    redisService.set(key, "stop", String.valueOf(longTime));
                }
                redisService.set(key, "pkg", String.valueOf(longTime));
                redisService.set(key, "online", "1");
                redisService.set(key, "run", "1");
            }
        }
        log.info("JCWL造定位数据成功，原始批次数量：[{}]", genPositions.size());
    }

    private List<String> getMappingImei(String imei) {
        JcwlImeiMapping mapping = JcwlImeiMapping.getByTrueImei(imei);
        if (Objects.isNull(mapping)) {
            return Collections.emptyList();
        }

        List<String> mappingImeis = new ArrayList<>();
        for (int i = mapping.getStartOffset(); i <= mapping.getEndOffset(); i++) {
            mappingImeis.add(String.valueOf(START_IMEI + i));
        }
        return mappingImeis;
    }

    public void genPositionTask() {
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        DateTime dateTime = DateUtil.parseDateTime(utcNowTime);
        String searchTime = getSearchTime(utcNowTime);
        List<GenPosition> byTime = genpositionService.getByTime(searchTime);
        log.info("定时推送位置任务，推送数量为：" + byTime.size());
        if (CollUtil.isEmpty(byTime)) {
            return;
        }
        for (GenPosition genPosition : byTime) {
            GwPosition mqPos = genpositionService.toMqPos(genPosition, dateTime.toJdkDate());
            MqMsg<GwPosition> mqMsg = new MqMsg<>();
            mqMsg.setMsgId(100);
            mqMsg.setData(mqPos);
            String msg = JSON.toJSONString(mqMsg);
            mqProducer.send(RocketMQConstant.TOPIC_GATEWAY_POSITION, msg);
            String key = "ter." + mqPos.getImei();
            String pointDt = mqPos.getPointDt();
            DateTime dateTime1 = DateUtil.parseDateTime(pointDt);
            Long longTime = dateTime1.getTime() + 8 * 60 * 60 * 1000;
            if (mqPos.getSpeed() > 5) {
                redisService.set(key, "stop", String.valueOf(longTime));
            }
            redisService.set(key, "pkg", String.valueOf(longTime));
            redisService.set(key, "online", "1");
            redisService.set(key, "run", "1");
        }
    }

    private List<GenPosition> filterPosition(List<GenPosition> genPositions) {
        return new ArrayList<>(
                genPositions.stream()
                        .collect(Collectors.toMap(GenPosition::getImei, Function.identity(), (oldValue, newValue) -> newValue))
                        .values()
        );
    }

    private String getSearchTime(String utcNowTime) {
        Calendar calendar = Calendar.getInstance();
        DateTime dateTime = DateUtil.parseDateTime(utcNowTime);
        calendar.setTime(dateTime.toJdkDate());
        int i = calendar.get(Calendar.DATE);
        String time;
        if (i % 2 == 0) {
            time = genpositionService.getBeginTime();
        } else {
            time = genpositionService.getNextTime();
        }
        String substring = utcNowTime.substring(10);
        return time + substring;
    }

    private String getJcwlSearchBaseTime(String utcNowTime) {
        // 获取当前日，判断是处于上半月还是下半月
        int day = Integer.parseInt(utcNowTime.substring(8, 10));
        if (day > 15) {
            return "2025-10-" + (day - 15) + utcNowTime.substring(10);
        }
        return "2025-10-" + day + utcNowTime.substring(10);
    }

}
