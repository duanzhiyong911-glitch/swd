package com.swd.ljdw.api.pojo.alarm;

import com.swd.ljdw.api.pojo.alarm.CarAlarmSwitchDto;
import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/21
 */
@Data
public class CarAlarmSwitchEditBatchByCarIdsDto {
    private List<Long> carIds;
    private List<CarAlarmSwitchDto> switches;
}
