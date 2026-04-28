package com.swd.ljdw.alarm.service;

import com.swd.ljdw.alarm.constant.OpenSourceAlarmCompensation;
import com.swd.ljdw.alarm.entity.dto.VideoMachineAlarmTaskDto;
import com.swd.ljdw.alarm.entity.dto.mq.*;
import com.swd.ljdw.api.pojo.user.punchrecord.RemotePunchRecordDto;

/**
 * @author LSY
 * @since 2023/8/21
 */
public interface MQProducer {
    @Deprecated
    void sendAppPushAlarm(String msg);

    void sendAppPushOrderResp(String msg);

    @Deprecated
    void sendEmailPushAlarm(String msg);

    void sendEmailPush(String msg);

    void sendOpenSourceLocation(String msg);

    void sendCarFinceAlarm(String msg);

    void sendOpenSourceAlarm(String msg);

    void sendOpenSourceAlarmCompensation(String msg, OpenSourceAlarmCompensation compensation);

    void sendCarInfoMsg(CarInfoMsgDto carInfoMsg);

    void sendPunchAlarm(RemotePunchRecordDto punchRecord);

    void sendAlarm(PositionDto position);

    void sendPushTw(PositionDto position, Integer msgId);

    void sendDelayAccOffMsg(CarInfoChangeMsgDto carInfoChangeMsg);

    void sendCmdToGatewayProtocol(String topic, TerControlDto terControl);

    void sendKingmedAssetsLocation(PositionDto position);

    void sendHellogilAssetsLocation(PositionDto position);

    void sendAisimAssetsLocation(PositionDto position);

    void sendTwRmLocation(PositionDto position);

    void sendAppPushMsg(AppPushMsgDto appPushMsgDto);

    void sendInsertPosition(String body, String hash);

    void sendPosLogInsertPosition(String body, String hash);

    void sendInsertBluetoothPosition(String body, String hash);

    /**
     * 视频设备告警数据清洗
     */
    void sendVideoMachineAlarmDataCleansQueue(VideoMachineAlarmTaskDto videoMachineAlarmTask);
}
