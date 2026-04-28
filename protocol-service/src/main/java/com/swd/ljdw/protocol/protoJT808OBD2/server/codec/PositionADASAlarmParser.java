package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.constant.AlarmTypeConstant;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.pojo.AttachInfo;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.StringUtil;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.util.ReferenceCountUtil;

import java.util.Objects;

/**
 * @author LSY
 * @since 2022/11/8
 */
public class PositionADASAlarmParser {
    /** 报警ID */
    private static final int ALARM_ID_INDEX = 0;
    private static final int ALARM_ID_LENGTH = 4;
    /** 标示状态 */
    private static final int FLAG_INDEX = ALARM_ID_INDEX + ALARM_ID_LENGTH;
    private static final int FLAG_LENGTH = 1;
    /** 报警/事件类型 */
    private static final int TYPE_INDEX = FLAG_INDEX + FLAG_LENGTH;
    private static final int TYPE_LENGTH = 1;
    /** 报警级别 */
    private static final int LEVEL_INDEX = TYPE_INDEX + TYPE_LENGTH;
    private static final int LEVEL_LENGTH = 1;
    /** 前车车速 */
    private static final int FORWARD_VEHICLE_SPEED_INDEX = LEVEL_INDEX + LEVEL_LENGTH;
    private static final int FORWARD_VEHICLE_SPEED_LENGTH = 1;
    /** 前车/行人距离 */
    private static final int FORWARD_DISTANCE_INDEX = FORWARD_VEHICLE_SPEED_INDEX + FORWARD_VEHICLE_SPEED_LENGTH;
    private static final int FORWARD_DISTANCE_LENGTH = 1;
    /** 偏离类型 */
    private static final int DEVIATING_TYPE_INDEX = FORWARD_DISTANCE_INDEX + FORWARD_DISTANCE_LENGTH;
    private static final int DEVIATING_TYPE_LENGTH = 1;
    /** 道路标志识别类型 */
    private static final int ROAD_MARKING_TYPE_INDEX = DEVIATING_TYPE_INDEX + DEVIATING_TYPE_LENGTH;
    private static final int ROAD_MARKING_TYPE_LENGTH = 1;
    /** 道路标志识别数据 */
    private static final int ROAD_MARKING_INDEX = ROAD_MARKING_TYPE_INDEX + ROAD_MARKING_TYPE_LENGTH;
    private static final int ROAD_MARKING_LENGTH = 1;
    /** 车速 */
    private static final int SPEED_INDEX = ROAD_MARKING_INDEX + ROAD_MARKING_LENGTH;
    private static final int SPEED_LENGTH = 1;
    /** 高程 */
    private static final int ALTITUDE_INDEX = SPEED_INDEX + SPEED_LENGTH;
    private static final int ALTITUDE_LENGTH = 2;
    /** 纬度 */
    private static final int LAT_INDEX = ALTITUDE_INDEX + ALTITUDE_LENGTH;
    private static final int LAT_LENGTH = 4;
    /** 经度 */
    private static final int LON_INDEX = LAT_INDEX + LAT_LENGTH;
    private static final int LON_LENGTH = 4;
    /** 日期时间 YY-MM-DD-hh-mm-ss（GMT+8 时间） */
    private static final int DATE_INDEX = LON_INDEX + LON_LENGTH;
    private static final int DATE_LENGTH = 6;
    /** 车辆状态 */
    private static final int STATUS_INDEX = DATE_INDEX + DATE_LENGTH;
    private static final int STATUS_LENGTH = 2;
    /** 报警标识号 */
    private static final int ALARM_IDENTITY_INDEX = STATUS_INDEX + STATUS_LENGTH;
    private static final int ALARM_IDENTITY_LENGTH = 16;

    public static Position parse(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        byte[] infoData = attachInfo.getInfoData();
        ByteBuf byteBuf = null;
        try {
//            if (Objects.nonNull(typeByImei)) {
//                Integer machineTypeId = typeByImei.getMachineTypeId();
//                if (MachineTypeEnum.G612.equalByMachineId(machineTypeId)
//                        || MachineTypeEnum.G612A.equalByMachineId(machineTypeId)
//                        || MachineTypeEnum.S17L.equalByMachineId(machineTypeId)
//                        || MachineTypeEnum.S17LA.equalByMachineId(machineTypeId)
//                        || MachineTypeEnum.G431.equalByMachineId(machineTypeId)
//                        || MachineTypeEnum.G481X.equalByMachineId(machineTypeId)
//                        || MachineTypeEnum.G481Z.equalByMachineId(machineTypeId)
//                        || MachineTypeEnum.G481D.equalByMachineId(machineTypeId)
//                        || MachineTypeEnum.G432.equalByMachineId(machineTypeId)
//                        || MachineTypeEnum.CD71.equalByMachineId(machineTypeId)) {
//                    int positionFirstMode = BitOperator.getBitAt(infoData, 13);
//                    int onOff = BitOperator.getBitAt(infoData, 14);
//                    position.getExDataMap().put(LocationEumDef.POSITION_FIRST_MODE_KEY, String.valueOf(positionFirstMode));
//                    position.getExDataMap().put(LocationEumDef.VOICE_ACTIVATED_RECORDING_SWITCH_KEY, String.valueOf(onOff));
//                    return position;
//                }
//            }
            byteBuf = Unpooled.copiedBuffer(infoData);
            short type = byteBuf.getUnsignedByte(TYPE_INDEX);
            ADASAlarmType adasAlarmType = ADASAlarmType.getByType(type);
            if (Objects.nonNull(adasAlarmType)) {
                int alarmType = adasAlarmType.getAlarmType();
                position.getAlarmSet().add(alarmType);
                String alarmIdentity = ByteBufUtil.hexDump(byteBuf, ALARM_IDENTITY_INDEX, ALARM_IDENTITY_LENGTH);
                // 报警标识，用于下发指令
                position.getExDataMap().put(LocationEumDef.EXT_ADAS_ALARM_IDENTITY + alarmType, alarmIdentity);
                // 附件批次号，用于下发指令和保存告警时关联附件批次
                position.getExDataMap().put(LocationEumDef.EXT_ADAS_ALARM_ATTACH_ID + alarmIdentity, StringUtil.getUUID().replaceAll("-",""));
            }
        } finally {
            ReferenceCountUtil.release(byteBuf);
        }

        return position;
    }

    private enum ADASAlarmType {
        /** 前向碰撞报警 Front Collision Warning */
        FCW((short)0x01, AlarmTypeConstant.ALARM_TYPE_FCW),
        /** 车道偏离报警 Lane Departure Warning */
        LDW((short) 0x02, AlarmTypeConstant.ALARM_TYPE_FDA),
        /** 车距过近报警 Headway Monitoring Warning */
        HMW((short) 0x03, AlarmTypeConstant.ALARM_TYPE_ACD),
        /** 行人碰撞报警 Pedestrian Collison Warning */
        PCW((short) 0x04, AlarmTypeConstant.ALARM_TYPE_UN_KNOW),
        /** 频繁变道报警 */
        FREQUENT_LANE_CHANGE_ALARM((short) 0x05, AlarmTypeConstant.ALARM_TYPE_UN_KNOW),
        /** 道路标识超限报警 */
        ROAD_SIGN_OVER_LIMIT_ALARM((short) 0x06, AlarmTypeConstant.ALARM_TYPE_UN_KNOW),
        /** 障碍物报警 */
        OBSTACLE_ALARM((short) 0x07, AlarmTypeConstant.ALARM_TYPE_UN_KNOW),
        /** 震动报警 */
        SHAKING_ALARM((short) 0x09, AlarmTypeConstant.ALARM_TYPE_SHAKING),
        /** 道路标志识别事件 */
        ROAD_SIGN_RECOGNITION((short) 0x10, AlarmTypeConstant.ALARM_TYPE_UN_KNOW),
        /** 主动抓拍事件 */
        PROACTIVELY_CAPTURE((short) 0x11, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);

        private short type;
        private int alarmType;

        public short getType() {
            return type;
        }

        public int getAlarmType() {
            return alarmType;
        }

        ADASAlarmType(short type, int alarmType) {
            this.type = type;
            this.alarmType = alarmType;
        }

        private static ADASAlarmType getByType(short type) {
            for (ADASAlarmType value : ADASAlarmType.values()) {
                if (value.type == type) {
                    return value;
                }
            }
            return null;
        }
    }
}
