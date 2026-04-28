package com.swd.ljdw.device.entity.pojo.vo;

import lombok.Data;

@Data
public class CarFenceStatisticVo {
    private Integer xh;
    private String fenceName;
    private Integer fenceType;
    /**入围栏车次数*/
    private Integer inFenceCarCount;
    /**出围栏车次数*/
    private Integer outFenceCarCount;
    /**出入围栏车辆数*/
    private Integer inOutCarNum;
    /**平均停留时长*/
    private Integer averageDurationTime;
}
