package com.swd.ljdw.alarm.config;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @author LSY
 * @since 2023/3/14
 */
@Data
@Component
@RefreshScope
public class ConsumerConfig {
    public static final String OCCUR_THRESHOLD = "occurThreshold";
    public static final String RESET_THRESHOLD = "resetThreshold";

    @Value("${consumer.static-speed-valve}")
    private Integer staticSpeedValve;
    @Value("${consumer.alarm-interval-second}")
    private Integer alarmIntervalSecond;
    @Value("${consumer.over-speed-low-limit}")
    private Integer overSpeedLowLimit;
    @Value("${consumer.over-speed-high-limit}")
    private Integer overSpeedHighLimit;
    @Value("${consumer.wireless-static-distance-valve}")
    private Integer wirelessStaticDistanceValve;
    @Value("${consumer.temperature-low-limit}")
    private Integer temperatureLowLimit;
    @Value("${consumer.temperature-low-limit-time}")
    private Integer temperatureLowLimitTime;
    @Value("${consumer.temperature-high-limit-time}")
    private Integer temperatureHighLimitTime;
    @Value("${consumer.temperature-high-limit}")
    private Integer temperatureHighLimit;
    @Value("${consumer.static-speed-valve-min}")
    private Integer staticSpeedValveMin;
    @Value("${consumer.static-speed-valve-max}")
    private Integer staticSpeedValveMax;
    @Value("${consumer.alarm-acc-timeout-interval-second}")
    private Integer alarmAccTimeoutIntervalSecond;
    @Value("${consumer.alarm-video-interval-second}")
    private Integer alarmVideoIntervalSecond;
    @Value("${consumer.power-lack-percent}")
    private Integer powerLackPercent;
    @Value("${consumer.alarm-low-oil-interval-second}")
    private Integer alarmLowOilIntervalSecond;
    @Value("#{'${consumer.lbs-location-only-first-allow-machine-ids}'.split(',')}")
    private List<Integer> lbsLocationOnlyFirstAllowMachineIds;
    @Value("#{T(com.swd.ljdw.alarm.config.ConsumerConfig).parse('${consumer.battery-break-map}')}")
    private Map<Integer, Map<String, Integer>> batteryBreakMap;
    @Value("#{T(com.swd.ljdw.alarm.config.ConsumerConfig).parse('${consumer.power-lack-map}')}")
    private Map<Integer, Map<String, Integer>> powerLackMap;

    public static Map<Integer, Map<String, Integer>> parse(String json) {
        return JSON.parseObject(json, new TypeReference<Map<Integer, Map<String, Integer>>>(){});
    }
}
