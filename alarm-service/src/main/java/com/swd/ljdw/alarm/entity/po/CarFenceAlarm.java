package com.swd.ljdw.alarm.entity.po;

import lombok.Data;
import org.apache.commons.codec.digest.DigestUtils;

import java.math.BigDecimal;
import java.util.Objects;

@Data
public class CarFenceAlarm {
    private Long fkId;
    private Integer fkIdType;
    private Long carFenceId;
    private Integer alarmType;
    private String imei;
    /**
     * 入围栏时间
     * */
    private String inTime;
    /**
     * 出围栏时间
     * */
    private String outTime;
    private String alarmTime;
    /**
     * 停留时长（s）
     * */
    private Integer durationTime;
    private String pointDt;
    private Double lon;
    private Double lat;

    /**
     * 报警围栏限速
     */
    private BigDecimal speedLimit;

    /**
     * 报警速度
     */
    private Integer speed;



    public String getUniqueKey () {

        StringBuilder sb = new StringBuilder();
        if (Objects.nonNull(fkId)) {
            sb.append(fkId);
        }
        if (Objects.nonNull(fkIdType)) {
            sb.append("|").append(fkIdType);
        }
        if (Objects.nonNull(carFenceId)) {
            sb.append("|").append(carFenceId);
        }
        if (Objects.nonNull(alarmType)) {
            sb.append("|").append(alarmType);
        }
        if (Objects.nonNull(imei)) {
            sb.append("|").append(imei);
        }
        if (Objects.nonNull(lat)) {
            sb.append("|").append(lat);
        }
        if (Objects.nonNull(lon)) {
            sb.append("|").append(lon);
        }
        if (Objects.nonNull(alarmTime)) {
            sb.append("|").append(alarmTime);
        }
        if (Objects.nonNull(pointDt)) {
            sb.append("|").append(pointDt);
        }
        return DigestUtils.md5Hex(sb.toString());
    }
}
