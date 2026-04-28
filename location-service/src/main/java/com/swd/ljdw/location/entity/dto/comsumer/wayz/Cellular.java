package com.swd.ljdw.location.entity.dto.comsumer.wayz;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Cellular {
    /**
     * 扫描到该基站时的时间戳（UTC 时
     */
    private Long timestamp;
    /**
     * 小区 ID，当 CDMA 时，为 BID（Base Station ID）
     */
    private Integer cellId;
    /**
     * 信号强度，单位为：-dBm, 取值范围：0 到-113dbm。
     * 即取真实信号强度的绝对值
     */
    private Integer signalStrength;
    /**
     * 基站类型，只能是以下值：gsm,wcdma,lte,cdma
     */
    private String radioType;
    /**
     * MCC 码
     */
    private Integer mobileCountryCode;
    /**
     * 当 CDMA 时，为 SID（System ID）
     */
    private Integer mobileNetworkCode;
    /**
     * 当 CDMA 时，为 NID（Network ID）
     * 当 LTE 时，为 TAC（TrackingArea c
     */
    private Integer locationAreaCode;
}
