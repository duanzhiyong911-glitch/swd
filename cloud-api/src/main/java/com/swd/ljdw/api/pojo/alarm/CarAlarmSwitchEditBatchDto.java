package com.swd.ljdw.api.pojo.alarm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/21
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarAlarmSwitchEditBatchDto {
    private Long carId;
    private List<CarAlarmSwitchDto> switches;
}
