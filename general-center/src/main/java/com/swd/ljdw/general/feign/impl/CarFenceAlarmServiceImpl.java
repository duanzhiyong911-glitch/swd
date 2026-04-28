package com.swd.ljdw.general.feign.impl;

import com.swd.ljdw.api.feign.alarm.RemoteCarFenceAlarmService;
import com.swd.ljdw.api.pojo.alarm.*;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.entity.pojo.CarFenceAlarm;
import com.swd.ljdw.general.entity.pojo.CarInOutFenceAlarm;
import com.swd.ljdw.general.feign.CarFenceAlarmService;
import com.swd.ljdw.general.util.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class CarFenceAlarmServiceImpl implements CarFenceAlarmService {

    @Autowired
    private RemoteCarFenceAlarmService remoteCarFenceAlarmService;

    @Override
    public List<Long> findCarFenceIdByPage(RemoteCarFenceIdDto dto) {
        JsonResult<List<Long>> jsonResult = remoteCarFenceAlarmService.findCarFenceIdByPage(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public List<CarFenceAlarm> findFenceAlarmsByPage(RemoteFenceAlarmDetailDto dto) {
        JsonResult<List<RemoteCarFenceAlarm>> jsonResult = remoteCarFenceAlarmService.findFenceAlarmsByPage(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, CarFenceAlarm.class))
                .orElse(null);
    }

    @Override
    public List<CarInOutFenceAlarm> findInOutFenceByPage(InOutFenceAlarmListDto dto) {
        JsonResult<List<RemoteCarInOutFenceAlarm>> jsonResult = remoteCarFenceAlarmService.findInOutFenceByPage(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, CarInOutFenceAlarm.class))
                .orElse(null);
    }

    @Override
    public List<CarInOutFenceAlarm> findInOutFenceByPageAndImeiList(InOutFenceAlarmListDto dto) {
        JsonResult<List<RemoteCarInOutFenceAlarm>> jsonResult = remoteCarFenceAlarmService.findInOutFenceByPageAndImeiList(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, CarInOutFenceAlarm.class))
                .orElse(null);
    }

    @Override
    public List<CarInOutFenceAlarm> findInterval(InOutFenceIntervalDto dto) {
        JsonResult<List<RemoteCarInOutFenceAlarm>> jsonResult = remoteCarFenceAlarmService.findInterval(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, CarInOutFenceAlarm.class))
                .orElse(null);
    }

}
