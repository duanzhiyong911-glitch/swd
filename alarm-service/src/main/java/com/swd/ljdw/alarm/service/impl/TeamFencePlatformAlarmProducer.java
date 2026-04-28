package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.entity.po.CarFence;
import com.swd.ljdw.alarm.service.CarFenceCacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author LSY
 * @since 2023/3/27
 */
@Component
public class TeamFencePlatformAlarmProducer extends FencePlatformAlarmProducer{
    @Autowired
    private CarFenceCacheService carFenceCacheService;

    @Override
    protected List<CarFence> getFenceList(String imei) {
        return carFenceCacheService.getTeamFenceByImei(imei);
    }
}
