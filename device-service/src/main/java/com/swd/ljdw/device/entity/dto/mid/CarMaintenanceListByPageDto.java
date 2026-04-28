package com.swd.ljdw.device.entity.dto.mid;

import lombok.Data;

/**
 * @author LSY
 * @since 2024/3/27
 */
@Data
public class CarMaintenanceListByPageDto {
    private Long carId;
    private String machineQueryStr;
    private Integer fkIdType;
    private Long fkId;
    private Integer type;
    private Integer status;
    private String parentLink;
}
