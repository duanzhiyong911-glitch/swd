package com.swd.ljdw.device.entity.dto.mid;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.constant.State;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.Map;
import java.util.Objects;

/**
 * @author LSY
 * @since 2024/3/4
 */
@Data
public class SearchServiceProviderDevicePageDto {
    private Long carId;
    private String machineName;
    private String imei;
    private Integer machineType;
    private String machineTypeName;
    private Integer serviceState;
    private Integer online;
    private Long userId;
    private String groupName;
    private Integer clientServiceStatus;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime activeTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime serviceTime;
    private Integer carType;
    private String remark;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone="GMT+8")
    private Date joinTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone="GMT+8")
    private Date saleTime;

    private static final String UNKNOWN_TIME = "-";

    public String calState(Map<Integer, String> translate) {
        if (Objects.isNull(activeTime)) {
            return translate.get(State.NOT_USED.getTransCode());
        }
        if (Objects.nonNull(serviceState)
                && (serviceState == 1 || serviceState == 2)) {
            return translate.get(State.EXPIRED.getTransCode());
        }
        return Objects.equals(online, 1) ? translate.get(State.ONLINE.getTransCode()) : translate.get(State.OFFLINE.getTransCode());
    }

    public String getActiveTimeDisplay() {
        return Objects.isNull(activeTime) ? UNKNOWN_TIME : activeTime.format(DateTimeUtil.FULL_DATE_TIME_FORMATTER);
    }

    public String getServiceTimeDisplay() {
        return Objects.isNull(serviceTime) ? UNKNOWN_TIME : serviceTime.format(DateTimeUtil.FULL_DATE_TIME_FORMATTER);
    }

    public String getJoinTimeDisplay() {
        return Objects.isNull(joinTime) ? UNKNOWN_TIME : DateTimeUtil.dateTimeToString(joinTime, DateTimeUtil.GENERAL_FORMAT);
    }

    public String getSaleTimeDisplay() {
        return Objects.isNull(saleTime) ? UNKNOWN_TIME : DateTimeUtil.dateTimeToString(saleTime, DateTimeUtil.GENERAL_FORMAT);
    }
}
