package com.swd.ljdw.device.entity.po;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author LSY
 * @since 2024/4/8
 */
@Data
public class CarPreupgradeBatchDetail {
    /** 批次详情id */
    private Long batchDetailId;
    /** 批次id */
    private Long batchId;
    /** imei */
    private String imei;
    /** 设备名称 */
    private String machineName;
    /** iccid */
    private String iccid;
    /** 批次创建时间 */
    private LocalDateTime createTime;
}
