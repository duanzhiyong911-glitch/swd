package com.swd.ljdw.device.entity.po;

import lombok.Data;

/**
 * @author LSY
 * @since 2024/3/26
 */
@Data
public class CarAllocateDetail {
    private Long allocateId;
    private String imei;
    private Integer machineTypeId;
    private String machineTypeName;
    private String machineName;
    private Long originDeptId;
    private String originDeptName;
}
