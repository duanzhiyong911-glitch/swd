package com.swd.ljdw.general.feign.impl;

import com.swd.ljdw.api.feign.alarm.RemoteCarPathPlanAlarmSwitchService;
import com.swd.ljdw.api.pojo.alarm.CarPathPlanAlarmVo;
import com.swd.ljdw.api.pojo.alarm.RemoteCarPathPlanAlarmSwitchQueryDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.entity.pojo.CarPathPlanAlarmSwitchQueryDto;
import com.swd.ljdw.general.feign.CarPathPlanAlarmSwitchService;
import com.swd.ljdw.general.util.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class CarPathPlanAlarmSwitchServiceImpl implements CarPathPlanAlarmSwitchService {

    @Autowired
    private RemoteCarPathPlanAlarmSwitchService remoteCarPathPlanAlarmSwitchService;

    @Override
    public List<CarPathPlanAlarmVo> queryList(CarPathPlanAlarmSwitchQueryDto queryDto) {
        RemoteCarPathPlanAlarmSwitchQueryDto remoteQueryDto = BeanUtil.copyToEntity(queryDto, RemoteCarPathPlanAlarmSwitchQueryDto.class);
        JsonResult<List<CarPathPlanAlarmVo>> jsonResult = remoteCarPathPlanAlarmSwitchService.queryListFeign(remoteQueryDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, CarPathPlanAlarmVo.class))
                .orElse(null);
    }

}
