package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.constant.AlarmTypeConstant;
import com.swd.ljdw.protocol.pojo.AttachInfo;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.util.BitOperator;

import lombok.extern.slf4j.Slf4j;

import java.util.Set;

/**
 * @author admin
 */
@Slf4j
public class PositionVideoAlarmParser {
    /**
     * 视频信号丢失报警
     */
    private static final Integer VIDEO_SIGNAL_LOSS_ALARM_INDEX = 0;
    /**
     * 视频信号遮挡报警
     */
    private static final Integer OCCLUDED_VIDEO_PICTURE_ALARM_INDEX = 1;
    /**
     * 存储单元故障报警
     */
    private static final Integer STORAGE_UNIT_FAILURE_ALARM_INDEX = 2;
    /**
     * 其他视频设备故障报警
     */
    private static final Integer OTHER_VIDEO_DEVICE_FAILURE_ALARM_INDEX = 3;
    /**
     * 客车超员报警
     */
    private static final Integer OVERCROWDED_ALARM = 4;
    /**
     * 异常驾驶行为报警
     */
    private static final Integer ABNORMAL_DRIVING_BEHAVIOR_ALARM = 5;
    /**
     * 特殊报警录像达到存储阈值报警
     */
    private static final Integer REACHES_STORAGE_THRESHOLD_ALARM = 6;
    public static Position parse(AttachInfo attachInfo, Position position){
        byte[] infoData = attachInfo.getInfoData();
        Set<Integer> alarmSet = position.getAlarmSet();
        if(BitOperator.getBitAt(infoData, VIDEO_SIGNAL_LOSS_ALARM_INDEX) == 1){
            alarmSet.add(AlarmTypeConstant.ALARM_TYPE_VIDEO_SIGNAL_LOSS);
        }
        if(BitOperator.getBitAt(infoData,OCCLUDED_VIDEO_PICTURE_ALARM_INDEX) == 1){
            alarmSet.add(AlarmTypeConstant.ALARM_TYPE_OCCLUDED_VIDEO_PICTURE);
        }
        if(BitOperator.getBitAt(infoData, STORAGE_UNIT_FAILURE_ALARM_INDEX) == 1){
            alarmSet.add(AlarmTypeConstant.ALARM_TYPE_STORAGE_UNIT_FAILURE);
        }
        if(BitOperator.getBitAt(infoData, OTHER_VIDEO_DEVICE_FAILURE_ALARM_INDEX) == 1){
            alarmSet.add(AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        }
        if(BitOperator.getBitAt(infoData, OVERCROWDED_ALARM) == 1){
            alarmSet.add(AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        }
        if(BitOperator.getBitAt(infoData, ABNORMAL_DRIVING_BEHAVIOR_ALARM) == 1){
            alarmSet.add(AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        }
        if(BitOperator.getBitAt(infoData, REACHES_STORAGE_THRESHOLD_ALARM) == 1){
            alarmSet.add(AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        }
        return position;
    }


}
