package com.swd.ljdw.device.entity.po;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author LSY
 * @since 2024/4/8
 */
@Data
public class CarPreimportBatch {
    /** 批次id */
    private Long batchId;
    /** 批次创建成员id */
    private Long employeeId;
    /** 批次创建成员所属企业id */
    private Long entId;
    /** 目标企业id */
    private Long targetEntId;
    /** 设备型号id */
    private Integer machineTypeId;
    /** 设备型号名称 */
    private String machineTypeName;
    /** 批次创建时间 */
    private LocalDateTime createTime;
}
