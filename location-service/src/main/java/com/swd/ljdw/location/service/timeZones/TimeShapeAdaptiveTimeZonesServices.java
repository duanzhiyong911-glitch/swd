package com.swd.ljdw.location.service.timeZones;


import com.swd.ljdw.commons.constant.PositionEumDef;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.location.consumer.service.TerminalCacheService;
import com.swd.ljdw.location.entity.dto.business.TimeZoneInfo;
import com.swd.ljdw.location.entity.dto.comsumer.GwPosition;
import com.swd.ljdw.location.entity.vo.CarInfoVo;
import com.swd.ljdw.location.service.RedisService;
import com.swd.ljdw.location.util.StringUtil;
import com.swd.ljdw.location.util.TimeZoneConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.iakovlev.timeshape.TimeZoneEngine;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class TimeShapeAdaptiveTimeZonesServices implements AdaptiveTimeZonesServices {


    private final RedisService redisService;


    private final TimeZoneConverter timeZoneConverter;

    private final TerminalCacheService terminalCacheService;

    public static final TimeZoneEngine ENGINE = TimeZoneEngine.initialize();


    @Override
    public ZoneId getZoneId(Double latitude, Double longitude) {
        return ENGINE.query(latitude, longitude)
                .orElse(null);
    }

    @Override
    public String getZoneIdStr(Double latitude, Double longitude) {
        return ENGINE.query(latitude, longitude)
                .map(ZoneId::toString)
                .orElse(null);
    }


    @Override
    public void doAdaptiveTimeZones(GwPosition targetPosition, CarInfoVo carInfoVo, GwPosition prePosition) {
        String imei = targetPosition.getImei();
        try {
            String timezone = carInfoVo.getTimezone();
            if (StringUtil.isEmpty(timezone)) {
                Double latitude = targetPosition.getLat();
                Double longitude = targetPosition.getLon();
                timezone = getZoneIdStr(latitude, longitude);
                redisService.set(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_TIMEZONE, timezone);

                // 对比lastPos的时区，如果不一致需删除；如果lastPos为空也删除
//                if (judgeByPos(prePosition, timezone)) {
                    // 重新计算 acc时间
                    String value = terminalCacheService.getLatestAccTime(imei);
                    if (StringUtil.isNotBlank(value)) {
                        String accCurStatus = targetPosition.getExDataMap().get(PositionEumDef.Ext_Acc_Status);
                        terminalCacheService.updateLatestAccTime(imei, DateTimeUtil.getUTCNowTime(), accCurStatus);
                        log.info("设备：{}，切换时区，重新计算acc时间", imei);
                    }
//                }
            }
            if (StringUtil.isEmpty(timezone)) {
                log.warn("设备：{}，获取时区失败！纬经度：{},{}", imei, targetPosition.getLat(), targetPosition.getLon());
                return;
            }

            String originalTime = targetPosition.getOriginalTime();
            TimeZoneInfo timeZoneInfo = timeZoneConverter.convertTimeZoneToTimeZoneInfo(originalTime, timezone);
            Long utcTimeLong = timeZoneInfo.getUtcTimeLong();
            String utcTimeStr = timeZoneInfo.getUtcTimeStr();
            ZoneId zoneId = timeZoneInfo.getZoneId();
            targetPosition.setPointDt(utcTimeStr);
            targetPosition.setLongTime(utcTimeLong);
            log.info("设备：{}，所在位置时区:{}，纬经度：{},{}", imei, timezone, targetPosition.getLat(), targetPosition.getLon());

            ZoneOffset offset = zoneId.getRules().getOffset(Instant.now());
            int hours = offset.getTotalSeconds() / 3600;
            int minutes = offset.getTotalSeconds() % 3600 / 60;
            log.info("设备：{}，utc时差：{}:{}，转换前时间:{}，转换后时间：{}，longTime:{}", imei, hours, minutes, originalTime, utcTimeStr, utcTimeLong);
        } catch (Exception e) {
            log.error("设备：{}，自适应时区转换异常:", imei, e);
        }
    }

    private boolean judgeByPos(GwPosition prePosition, String currentTimeZone) {
        if (Objects.isNull(prePosition)) {
            return true;
        }
        String preTimezone = getZoneIdStr(prePosition.getLat(), prePosition.getLon());
        log.info("设备：{}，上一个位置时区:{}，纬经度：{},{}", prePosition.getImei(), preTimezone, prePosition.getLat(), prePosition.getLon());
        return !StringUtils.equalsIgnoreCase(preTimezone, currentTimeZone);
    }

}
