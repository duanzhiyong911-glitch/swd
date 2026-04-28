package com.swd.ljdw.device.feign.impl;

import com.google.common.collect.Maps;
import com.swd.ljdw.api.feign.alarm.RemoteCarPathPlanAlarmSwitchService;
import com.swd.ljdw.api.pojo.alarm.CarPathPlanAlarmVo;
import com.swd.ljdw.api.pojo.alarm.RemoteQueryIdsReq;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.convertor.CarPathPlanAlarmSwitchConvertor;
import com.swd.ljdw.device.entity.dto.mid.CarPathPlanAlarmDto;
import com.swd.ljdw.device.feign.CarPathPlanAlarmSwitchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class CarPathPlanAlarmSwitchServiceImpl implements CarPathPlanAlarmSwitchService {

    @Autowired
    private RemoteCarPathPlanAlarmSwitchService remoteCarPathPlanAlarmSwitchService;

    @Override
    public CarPathPlanAlarmDto query(Long id) {
        JsonResult<CarPathPlanAlarmVo> jsonResult = remoteCarPathPlanAlarmSwitchService.query(id);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarPathPlanAlarmSwitchConvertor.INSTANCE::remoteVoToDto)
                .orElse(null);
    }

    @Override
    public Map<Long, CarPathPlanAlarmDto> queryByIds(List<Long> ids) {
        JsonResult<Map<Long, CarPathPlanAlarmVo>> jsonResult = remoteCarPathPlanAlarmSwitchService.queryIds(RemoteQueryIdsReq.builder().ids(ids).build());
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(item->this.remoteVoToDto(item))
                .orElse(null);
    }

    private Map<Long, CarPathPlanAlarmDto> remoteVoToDto(Map<Long, CarPathPlanAlarmVo> voMap){
        Map<Long, CarPathPlanAlarmDto> resultMap = Maps.newHashMap();
        for (Map.Entry<Long, CarPathPlanAlarmVo> entry : voMap.entrySet()) {
            Long key = entry.getKey();
            CarPathPlanAlarmDto carPathPlanAlarmDto = CarPathPlanAlarmSwitchConvertor.INSTANCE.remoteVoToDto(entry.getValue());
            resultMap.put(key, carPathPlanAlarmDto);
        }
        return resultMap;
    }
}
