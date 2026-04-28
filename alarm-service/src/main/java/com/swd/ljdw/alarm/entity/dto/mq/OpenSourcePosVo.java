package com.swd.ljdw.alarm.entity.dto.mq;

import lombok.Data;

/**
 * @author LSY
 * @since 2023/5/27
 */
@Data
public class OpenSourcePosVo {
    /** imei */
    private String imei;
    /** 定位时间 */
    private String pointDt;
    /** 经度 */
    private Double lon;
    /** 纬度 */
    private Double lat;
    /** 地址 */
    private String address;
    /** 速度 */
    private Integer speed;
    /** 方向 */
    private Integer dir;
    /** 告警 */
    private String alarm;
    /** 扩展字段 */
    private String exData;
    /** 备注 */
    private String remark;
}
