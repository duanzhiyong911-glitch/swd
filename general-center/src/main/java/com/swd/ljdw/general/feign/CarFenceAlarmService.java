package com.swd.ljdw.general.feign;

import com.swd.ljdw.api.pojo.alarm.*;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.entity.pojo.CarFenceAlarm;
import com.swd.ljdw.general.entity.pojo.CarInOutFenceAlarm;
import com.swd.ljdw.general.util.BeanUtil;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @author zcone
 */
public interface CarFenceAlarmService {

    List<Long> findCarFenceIdByPage(RemoteCarFenceIdDto dto);

    List<CarFenceAlarm> findFenceAlarmsByPage(RemoteFenceAlarmDetailDto dto);

    List<CarInOutFenceAlarm> findInOutFenceByPage(InOutFenceAlarmListDto dto);

    List<CarInOutFenceAlarm> findInOutFenceByPageAndImeiList(InOutFenceAlarmListDto dto);

    List<CarInOutFenceAlarm> findInterval(InOutFenceIntervalDto dto);

}
