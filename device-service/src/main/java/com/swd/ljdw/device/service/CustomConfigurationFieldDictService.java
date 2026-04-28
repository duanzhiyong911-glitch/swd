package com.swd.ljdw.device.service;

import com.swd.ljdw.api.pojo.device.RemoteMonitorCarsVo;
import com.swd.ljdw.device.entity.pojo.monitor.MonitorGroupVo;

import java.util.List;

/**
 * @author lrk
 * @date 2025/12/12
 */
public interface CustomConfigurationFieldDictService {

    /**
     * 填充自定义配置字段信息
     * @param monitorGroupVoList
     * @param lang
     */
    void fillCustomInfoList(List<MonitorGroupVo> monitorGroupVoList, String lang, String clientType);

    boolean checkFillCustomInfoList(String clientType, String appVersion);

    /**
     * 填充单台设备自定义配置字段信息
     * @param monitorCar 监控设备信息
     */
    void fillSingleCarCustomInfo (RemoteMonitorCarsVo monitorCar, String lang);
}
