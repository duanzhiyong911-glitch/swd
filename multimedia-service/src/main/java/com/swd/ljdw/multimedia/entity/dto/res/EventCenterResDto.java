package com.swd.ljdw.multimedia.entity.dto.res;

import com.swd.ljdw.multimedia.entity.dto.MachineAlarmDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author LJY
 */
@Data
public class EventCenterResDto {
    /**
     * 设备告警
     */
    @ApiModelProperty(value = "设备报警列表")
    private List<MachineAlarmDto> machineAlarmList;
}

