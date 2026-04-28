package com.swd.ljdw.alarm.entity.dto.mq;

import com.swd.ljdw.alarm.util.DateTimeUtil;
import com.swd.ljdw.alarm.util.StringUtil;
import lombok.Data;

import java.util.Date;
import java.util.Optional;

/**
 * 云康数据定位数据
 * @author LSY
 * @since 2023/8/2
 */
@Data
public class YunkangPosVo {
    private String deviceNumber;
    private Properties properties;
    /** 时间戳(UTC+8) */
    private Long timestamp;

    public YunkangPosVo(String deviceNumber, Double longitude, Double latitude, Double electricity, Long timestamp) {
        this.deviceNumber = deviceNumber;
        this.properties = new Properties(longitude, latitude, electricity);
        this.timestamp = timestamp;
    }

    @Data
    static class Properties {
        private Gps gps;
        private Double electricity;

        public Properties(Double longitude, Double latitude, Double electricity) {
            this.gps = new Gps(longitude, latitude);
            this.electricity = electricity;
        }
    }

    @Data
    static class Gps {
        private Double longitude;
        private Double latitude;

        public Gps(Double longitude, Double latitude) {
            this.longitude = longitude;
            this.latitude = latitude;
        }
    }

    public static YunkangPosVo from(OpenSourcePosVo openSourcePosVo) {
        Long timestamp = Optional.ofNullable(openSourcePosVo)
                .map(OpenSourcePosVo::getPointDt)
                .map(DateTimeUtil::UTCStringToDateTime)
                .map(Date::getTime)
                .orElseThrow(() -> new IllegalArgumentException("缺失定位时间"));

        Double power = Optional.ofNullable(openSourcePosVo)
                .map(OpenSourcePosVo::getExData)
                .map(StringUtil::string2ExDataMap)
                .map(map -> map.get("power"))
                .map(Double::new)
                .orElse(null);
        return new YunkangPosVo(openSourcePosVo.getImei(), openSourcePosVo.getLon(), openSourcePosVo.getLat(), power, timestamp);
    }
}
