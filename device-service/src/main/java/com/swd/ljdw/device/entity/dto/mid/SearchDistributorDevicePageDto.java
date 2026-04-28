package com.swd.ljdw.device.entity.dto.mid;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.swd.ljdw.commons.constant.CarServiceStateConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.constant.State;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Map;
import java.util.Objects;

/**
 * @author LSY
 * @since 2024/3/4
 */
@Data
public class SearchDistributorDevicePageDto {
    private Long entId;
    private Long carId;
    private String machineName;
    private String imei;
    private Integer machineType;
    private String machineTypeName;
    private String carNo;
    private BigDecimal fuelConsumption;
    private String simNo;
    private String iccid;
    private Integer serviceState;
    private Integer online;
    private String groupName;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime activeTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime serviceTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime customExpireTime;
    private Long versionId;
    private Boolean lifetime;
    private Integer carType;
    private String remark;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone="GMT+8")
    private Date joinTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone="GMT+8")
    private Date saleTime;

    private String agentRemark;

    private Long carGroupId;

    private static final String UNKNOWN_TIME = "-";

    public String calState(Map<Integer, String> translate) {
        return translate.get(calState().getTransCode());
    }
    public Integer calStateValue() {
        return calState().getState();
    }
    public State calState() {
        // 老B端迁移后，存在activeTime是null，但是serviceState为1(已过期)的设备。产品决定沿用老B端逻辑，将这部分设备视为过期。 (旧）
        //新：2025-09-16 。 产品认定只要是未激活且过期，显示为未使用
        if (Objects.isNull(activeTime)
                && (CarServiceStateConstant.EXPIRED.equals(serviceState)
                 ||CarServiceStateConstant.BUFFER_PERIOD.equals(serviceState))) {
            return State.NOT_USED;
        }
        if (Objects.isNull(activeTime)) {
            return State.NOT_USED;
        }
        if (Objects.nonNull(serviceState)
                && (serviceState == 1 || serviceState == 2)) {
            return State.EXPIRED;
        }
        return Objects.equals(online, 1) ? State.ONLINE : State.OFFLINE;
    }

    public String getActiveTimeDisplay() {
        return Objects.isNull(activeTime) ? UNKNOWN_TIME : activeTime.format(DateTimeUtil.FULL_DATE_TIME_FORMATTER);
    }

    public String getServiceTimeDisplay() {
        return Objects.nonNull(getActiveTime()) ? getServiceTime().format(DateTimeUtil.FULL_DATE_TIME_FORMATTER) : UNKNOWN_TIME;
    }

    public String getServiceTimeFormat() {
        return getServiceTime().format(DateTimeUtil.FULL_DATE_TIME_FORMATTER);
    }


    public String getCustomExpireTimeDisplay() {
        return Objects.equals(getCustomExpireTime(), getServiceTime()) ? getServiceTimeDisplay() : getCustomExpireTime().format(DateTimeUtil.FULL_DATE_TIME_FORMATTER);
    }

    public String getCustomExpireTimeFormat() {
        return getCustomExpireTime().format(DateTimeUtil.FULL_DATE_TIME_FORMATTER);
    }

    public String getJoinTimeDisplay() {
        return Objects.isNull(joinTime) ? UNKNOWN_TIME : DateTimeUtil.dateTimeToString(joinTime, DateTimeUtil.GENERAL_FORMAT);
    }

    public String getSaleTimeDisplay() {
        return Objects.isNull(saleTime) ? UNKNOWN_TIME : DateTimeUtil.dateTimeToString(saleTime, DateTimeUtil.GENERAL_FORMAT);
    }

}
