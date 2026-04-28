package com.swd.ljdw.device.feign;

import com.swd.ljdw.device.entity.dto.mid.CarPathPlanAlarmDto;

import java.util.List;
import java.util.Map;

public interface CarPathPlanAlarmSwitchService {

    CarPathPlanAlarmDto query(Long id);

    Map<Long, CarPathPlanAlarmDto> queryByIds(List<Long> ids);
}
