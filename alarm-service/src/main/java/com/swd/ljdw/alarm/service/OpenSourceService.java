package com.swd.ljdw.alarm.service;

import com.swd.ljdw.alarm.constant.OpenSourceAlarmCompensation;
import com.swd.ljdw.alarm.entity.dto.mq.CarInfoChangeMsg;
import com.swd.ljdw.alarm.entity.dto.mq.MqMsgOpenSourceAlarmDto;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.entity.po.MachineAlarm;
import com.swd.ljdw.alarm.entity.po.OpenSourcePushRecord;

/**
 * 开放资源业务层
 * @author LiuYadai 2023年1月12日11:24:57
 */
public interface OpenSourceService {

    /**
     * 推送告警至指定平台
     *
     * @param machineAlarm 告警列表
     */
    void pushAlarmToSpecifyPlatform(MachineAlarm machineAlarm);

    void pushLocationToSpecifyPlatform(PositionDto position);

    /**
     * 保存推送的开放资源消息记录
     *
     * @param recordList 开放资源消息推送记录
     */
    void saveOpenSourcePushRecordList(OpenSourcePushRecord recordList);

    /**
     * 更新一条记录
     */
    int update(OpenSourcePushRecord openSourcePushRecord);

    void pushAlarmMsgByHttp(MqMsgOpenSourceAlarmDto mqMsg, OpenSourceAlarmCompensation nextRoutingKey, Integer frequency);

    void processCarInfoChangeMsg(CarInfoChangeMsg carInfoChangeMsg);
}
