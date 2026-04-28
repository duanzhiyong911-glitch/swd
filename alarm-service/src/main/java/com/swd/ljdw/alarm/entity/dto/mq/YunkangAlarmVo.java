package com.swd.ljdw.alarm.entity.dto.mq;

import com.swd.ljdw.alarm.entity.dto.mid.OpenSourceAlarmDto;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import lombok.Data;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2023/8/2
 */
@Data
public class YunkangAlarmVo {
    private String deviceNumber;
    private String identifier = "alarm";
    private Parameters parameters;
    /** 时间戳(UTC+8) */
    private Long timestamp;

    public YunkangAlarmVo(String deviceNumber, String content, Long timestamp) {
        this.deviceNumber = deviceNumber;
        this.parameters = new Parameters(content);
        this.timestamp = timestamp;
    }

    @Data
    static class Parameters {
        private String content;

        public Parameters(String content) {
            this.content = content;
        }
    }

    public static YunkangAlarmVo formList(List<OpenSourceAlarmDto> openSourceAlarmVoList) {
        OpenSourceAlarmDto openSourceAlarmVo = CollectionUtils.firstElement(openSourceAlarmVoList);
        Long timestamp = Optional.ofNullable(openSourceAlarmVo)
                .map(OpenSourceAlarmDto::getAlarmTime)
                .map(DateTimeUtil::UTCStringToDateTime)
                .map(Date::getTime)
                .orElseThrow(() -> new IllegalArgumentException("缺失告警时间"));

        String content = openSourceAlarmVoList.stream()
                .map(OpenSourceAlarmDto::getAlarmType)
                .map(Objects::toString)
                .map(AlarmTypeConstant::getAlarmTrans)
                .collect(Collectors.joining(","));

        return new YunkangAlarmVo(openSourceAlarmVo.getImei(), content, timestamp);
    }
}
