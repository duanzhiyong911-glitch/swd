package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.constant.*;
import com.swd.ljdw.protocol.pojo.AttachInfo;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.util.*;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.util.ReferenceCountUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

/**
 * @author Eric
 * @since 2022/11/8
 */
@Slf4j
public class PositionDSMAlarmParser {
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
//                if (MachineTypeEnum.G431.equalByMachineId(machineTypeId)
//                        || MachineTypeEnum.G481X.equalByMachineId(machineTypeId)
//                        || MachineTypeEnum.G481Z.equalByMachineId(machineTypeId)
//                        || MachineTypeEnum.G481D.equalByMachineId(machineTypeId)
//                        || MachineTypeEnum.G432.equalByMachineId(machineTypeId)) {
//                    // 0x00 远程开机 、 远程关机 0x01、0x02
//                    int zMark = BitOperator.byteToInteger(infoData);
//
//                    String imei = position.getImei();
//                    TerminalService terminalService = ApplicationContextUtils.getBean(TerminalService.class);
//                    // 缓存上的状态是远程关机，则更新为开机，让设备上线
//                    if (zMark == 0) {
//                        log.info("设备在线-远程开机-imei={}", imei);
//                        terminalService.updateTerRemoteOfflineStatus(imei, RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_NO);
//                        //更新最新通讯时间及首次激活
//                        terminalService.updatePacketTimeAndActiveTime(imei);
//                        //更新在线状态及统计
//                        terminalService.updateOnline(imei);
//                    }else {
//                        log.info("设备在线-远程关机-imei={}", imei);
//                        terminalService.updateTerRemoteOfflineStatus(imei, RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_YES);
//                        //更新为远程关机，让设备离线
//                        terminalService.delOnlineCacheByImei(imei);
//                    }
//                    return position;
//                }
//            }

            byteBuf = Unpooled.copiedBuffer(infoData);
            short type = byteBuf.getUnsignedByte(TYPE_INDEX);
            DSMAlarmType dsmAlarmType = DSMAlarmType.getByType(type);
            if (Objects.nonNull(dsmAlarmType)) {
                int alarmType = dsmAlarmType.getAlarmType();
                position.getAlarmSet().add(alarmType);
                String alarmIdentity = ByteBufUtil.hexDump(byteBuf, ALARM_IDENTITY_INDEX, ALARM_IDENTITY_LENGTH);
                // 报警标识，用于下发指令   协议那里写着报警标识号
                position.getExDataMap().put(LocationEumDef.EXT_DSM_ALARM_IDENTITY + alarmType, alarmIdentity);
                // 附件批次号，用于下发指令和保存告警时关联附件批次
                position.getExDataMap().put(LocationEumDef.EXT_DSM_ALARM_ATTACH_ID + alarmIdentity, StringUtil.getUUID().replaceAll("-",""));
            }
        } finally {
            ReferenceCountUtil.release(byteBuf);
        }

        return position;
    }

    private enum DSMAlarmType {
        /** 疲劳驾驶报警 Fatigue driving alarm */
        FDA((short)0x01, AlarmTypeConstant.ALARM_TYPE_FD),
        /** 接打电话报警 Call the police */
        CTP((short) 0x02, AlarmTypeConstant.ALARM_TYPE_CTP),
        /** 抽烟报警 Smoking alarm */
        SA((short) 0x03, AlarmTypeConstant.ALARM_TYPE_SA),
        /** 分神驾驶报警 Distracted driving alarm */
        DDA((short) 0x04, AlarmTypeConstant.ALARM_TYPE_DDA),
        /** 驾驶员异常报警 Driver abnormal alarm */
        DAA((short) 0x05, AlarmTypeConstant.ALARM_TYPE_DAA),
        /**
         * 未系安全带报警
         */
        SBC((short) 0x0A, AlarmTypeConstant.ALARM_TYPE_SAFETY_BELT_CLOSE);
//        /** 用户自定义 */
//        ROAD_SIGN_OVER_LIMIT_ALARM((short) 0x06, MachineAlarmTypeDef.ALARM_UN_KNOW),
//        /** 用户自定义 */
//        OBSTACLE_ALARM((short) 0x07, MachineAlarmTypeDef.ALARM_UN_KNOW),
//        /** 用户自定义 */
//        SHAKING_ALARM((short) 0x09, MachineAlarmTypeDef.ALARM_SHAKING),
//        /** 道路标志识别事件 */
//        ROAD_SIGN_RECOGNITION((short) 0x10, MachineAlarmTypeDef.ALARM_UN_KNOW),
//        /** 主动抓拍事件 */
//        PROACTIVELY_CAPTURE((short) 0x11, MachineAlarmTypeDef.ALARM_UN_KNOW);

        private short type;
        private int alarmType;

        public short getType() {
            return type;
        }

        public int getAlarmType() {
            return alarmType;
        }

        DSMAlarmType(short type, int alarmType) {
            this.type = type;
            this.alarmType = alarmType;
        }

        private static DSMAlarmType getByType(short type) {
            for (DSMAlarmType value : DSMAlarmType.values()) {
                if (value.type == type) {
                    return value;
                }
            }
            return null;
        }
    }
}

