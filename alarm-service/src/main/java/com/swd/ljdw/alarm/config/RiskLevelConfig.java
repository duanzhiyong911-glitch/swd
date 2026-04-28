package com.swd.ljdw.alarm.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author lrk
 * @date 2025/3/17
 */
@Component
@ConfigurationProperties(prefix = "alarm.event.risk")
public class RiskLevelConfig {

    @Setter
    private List<RiskLevelConfigItem> configs;

    private Map<Integer, Integer> alarmType2RiskLevel;

    private Map<Integer, List<Integer>> riskLevel2AlarmTypes;

    @PostConstruct
    public void init(){
        alarmType2RiskLevel = configs.stream()
                .collect(Collectors.toMap(RiskLevelConfigItem::getAlarmType, RiskLevelConfigItem::getRiskLevelType, (a, b) -> a));

        riskLevel2AlarmTypes = configs.stream()
                .collect(Collectors.groupingBy(
                        RiskLevelConfigItem::getRiskLevelType,
                        Collectors.mapping(RiskLevelConfigItem::getAlarmType, Collectors.toList())));
    }

    public Integer getRiskLevelByAlarmType(Integer alarmType) {
        Integer levelType = alarmType2RiskLevel.get(alarmType);
        if (Objects.isNull(levelType)) {
            return -1;
        }
        return levelType;
    }

    public List<Integer> getAlarmTypesByRiskLevel(Integer riskLevel) {
        return riskLevel2AlarmTypes.get(riskLevel);
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RiskLevelConfigItem {
        private int alarmType;
        private int riskLevelType;
    }

}
