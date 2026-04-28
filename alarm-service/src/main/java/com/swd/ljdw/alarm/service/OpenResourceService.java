package com.swd.ljdw.alarm.service;


import com.swd.ljdw.alarm.entity.po.MachineAlarm;

/**
 * 对外开放资源的业务处理
 * @author LiuYadai 2023年1月9日16:08:36
 */
public interface OpenResourceService {

    /**
     * 将设备告警信息推送给指定
     *
     * @param machineAlarm
     */
    void pushMachineAlarmMsgToQueue(MachineAlarm machineAlarm);
}
