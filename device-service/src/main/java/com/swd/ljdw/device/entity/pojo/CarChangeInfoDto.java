package com.swd.ljdw.device.entity.pojo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author LSY
 * @since 2024/3/7
 */
@Data
public class CarChangeInfoDto {
    private Long carId;
    private String imei;
    private String machineName;
    private Integer machineType;
    private Long entId;
    private Long deptId;
    private Long versionId;

    private String customExpireTime;


}
