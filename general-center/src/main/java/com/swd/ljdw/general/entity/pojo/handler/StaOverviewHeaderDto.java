package com.swd.ljdw.general.entity.pojo.handler;

import lombok.Data;

@Data
public class StaOverviewHeaderDto {

    /**
     * 设备数量
     */
    private Integer deviceCount;

    /**
     * 总计里程
     */
    private String totalMileage;

    /**
     * 总计超速
     */
    private Integer overSpeed;

    /**
     * 总计停留
     */
    private Integer stopCount;

}
