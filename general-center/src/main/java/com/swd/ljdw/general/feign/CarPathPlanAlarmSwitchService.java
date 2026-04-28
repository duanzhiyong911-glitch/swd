package com.swd.ljdw.general.feign;

import com.swd.ljdw.api.pojo.alarm.CarPathPlanAlarmVo;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.general.entity.pojo.CarPathPlanAlarmSwitchQueryDto;

import java.util.List;

/**
 * @author zcone
 */
public interface CarPathPlanAlarmSwitchService {

    List<CarPathPlanAlarmVo> queryList(CarPathPlanAlarmSwitchQueryDto queryDto);

}
