package com.swd.ljdw.general.entity.pojo.media;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author LJY
 */
@Data
public class EventCenterRespVO {
    /**
     * 设备告警
     */
    @ApiModelProperty(value = "设备报警列表")
    private List<MachineAlarmVo> machineAlarmList;
}

