package com.swd.ljdw.device.entity.dto.mid;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.constant.State;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;
import java.util.Objects;

/**
 * @author LSY
 * @since 2024/3/4
 */
@Data
public class SearchGovernmentEnterpriseDevicePageDto {
    private Long carId;
    private String machineName;
    private String imei;
    private Integer machineType;
    private String machineTypeName;
    private String carNo;
    private BigDecimal fuelConsumption;
    private String simNo;
    private Integer serviceState;
    private Integer online;
    private String groupName;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone="GMT+8")
    private Date activeTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone="GMT+8")
    private Date serviceTime;
    private Long versionId;
    private Boolean lifetime;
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
        return Objects.isNull(activeTime) ? UNKNOWN_TIME : DateTimeUtil.dateTimeToString(activeTime, DateTimeUtil.GENERAL_FORMAT);
    }

    public String getServiceTimeDisplay(String lifetimeDisplay) {
        if (Objects.isNull(activeTime)) {
            return UNKNOWN_TIME;
        }
        return Objects.equals(lifetime, Boolean.TRUE) ? lifetimeDisplay : DateTimeUtil.dateTimeToString(serviceTime, DateTimeUtil.GENERAL_FORMAT);
    }

    public String getJoinTimeDisplay() {
        return Objects.isNull(joinTime) ? UNKNOWN_TIME : DateTimeUtil.dateTimeToString(joinTime, DateTimeUtil.GENERAL_FORMAT);
    }

    public String getSaleTimeDisplay() {
        return Objects.isNull(saleTime) ? UNKNOWN_TIME : DateTimeUtil.dateTimeToString(saleTime, DateTimeUtil.GENERAL_FORMAT);
    }
}
