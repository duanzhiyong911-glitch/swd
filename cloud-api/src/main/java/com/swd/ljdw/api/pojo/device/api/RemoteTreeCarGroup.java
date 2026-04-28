package com.swd.ljdw.api.pojo.device.api;

import lombok.Data;

import java.util.List;

/**
 * @Description RemoteTreeCarGroup
 * @Author wangyi
 * @Date 2025-02-20
 */
@Data
public class RemoteTreeCarGroup {
    private List<TreeCar> cars;
    /** 分组 */
    private List<OpenApiCarGroupDto> groups;
    /** 车辆状态 */
    private List<OpenApiCarStatusDto> carStatus;
}
