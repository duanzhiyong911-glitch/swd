package com.swd.ljdw.api.pojo.alarm;

import com.swd.ljdw.api.pojo.device.RemoteCarDto;
import lombok.Data;

import java.util.List;

/**
 * @author zcone
 */
@Data
public class MachineAlarmQueryGroupByCarDto {

    private List<RemoteCarDto> cars;

    private String startTime;

    private String endTime;
    
    private Long entId;

    private Long carId;
}
