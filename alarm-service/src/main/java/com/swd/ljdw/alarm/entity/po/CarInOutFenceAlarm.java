package com.swd.ljdw.alarm.entity.po;

import lombok.Data;
import org.apache.commons.codec.digest.DigestUtils;

import java.util.Objects;

@Data
public class CarInOutFenceAlarm {
    private Long id;
    private Long fkId;
    private Integer fkIdType;
    private Long carFenceId;
    private String imei;
    private String inTime;
    private String outTime;
    private Integer duration;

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
        if (Objects.nonNull(imei)) {
            sb.append("|").append(imei);
        }
        if (Objects.nonNull(inTime)) {
            sb.append("|").append(inTime);
        }
        if (Objects.nonNull(outTime)) {
            sb.append("|").append(outTime);
        }
        if (Objects.nonNull(duration)) {
            sb.append("|").append(duration);
        }
        return DigestUtils.md5Hex(sb.toString());
	}
}
