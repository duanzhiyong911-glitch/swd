package com.swd.ljdw.location.consumer.service;

import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.location.entity.dto.comsumer.Terminal;
import com.swd.ljdw.location.feign.dto.CarOilDto;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface TerminalCacheService {

    Terminal getTypeByImei(String imei);

    Long getLatestStopTime(String imei);

    void updateLatestStopTime(String imei, Long longTime);

    Integer getLatestCarStatus(String imei);

    void updateLatestCarStatus(String imei, Integer carStatus);

    String getLatestAccTime(String imei);

    void updateLatestAccTime(String imei, String time, String accState);

    void deleteAccTime(String imei);

    Map<Integer, CarAlarmSwitch> getCarAlarmSwitch(String imei);

    CarOilDto getCarOilByGrade(String imei, Integer grade);

    List<String> getExcludeCellIds(String imei);

    Date getActiveTimeByImei(String imei);

    String getConsumeSwitchSignal(String imei);
}
