package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.pojo.AttachInfo;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.util.BitOperator;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.util.ReferenceCountUtil;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;

/**
 * @author LSY
 * @since 2022/9/14
 */
public class PositionBasicDataAttachParser {

    /** 总里程数据(米) **/
    private static final int TOTAL_MILEAGE_ID = 0x0003;
    /** 总油耗数据(毫升) **/
    private static final int TOTAL_FUEL_CONSUMPTION_ID = 0x0004;
    /** 总运行时长(秒) **/
    private static final int TOTAL_RUNTIME_ID = 0x0005;
    /** 总熄火时长(秒) **/
    private static final int TOTAL_SHUTDOWN_TIME_ID = 0x0006;
    /** 总怠速时长(秒) **/
    private static final int TOTAL_IDLE_TIME_ID = 0x0007;
    /** 加速度 **/
    private static final int ACCELERATION_ID = 0x0010;
    /** 车辆状态表 **/
    private static final int VEHICLE_STATUS_ID = 0x0011;
    /** 车辆电压(0.1V) **/
    private static final int VEHICLE_VOLTAGE_ID = 0x0012;
    /** 终端内置电池电压(单位 0.1V -- S722L的为0.01V) **/
    private static final int TERMINAL_BUILT_IN_BATTERY_VOLTAGE_ID = 0x0013;
    /** CSQ值 **/
    private static final int CSQ_ID = 0x0014;
    /** 车型ID **/
    private static final int MODEL_ID_ID = 0x0015;
    /** OBD协议类型 **/
    private static final int OBD_PROTOCOL_ID = 0x0016;
    /** 驾驶循环标签 **/
    private static final int DRIVING_CYCLE_LABEL_ID = 0x0017;
    /** GPS收星数 **/
    private static final int GPS_COUNT_ID = 0x0018;
    /** GPS位置精度 **/
    private static final int GPS_LOCATION_ACCURACY_ID = 0x0019;
    /** GPS平均信噪比(db) **/
    private static final int GPS_AVERAGE_SNR_ID = 0x001A;
    /** GPS天线状态 **/
    private static final int GPS_ANTENNA_STATUS_ID = 0x001B;
    /** 设备拔出状态[定制] **/
    private static final int DEVICE_UNPLUGGED_STATE_ID = 0x001D;
    /** 累计里程(米) **/
    private static final int ACCUMULATED_MILEAGE_ID = 0x001E;
    /** 点火类型 **/
    private static final int IGNITION_TYPE_ID = 0x0020;
    /** 碳排放量(g) **/
    private static final int CARBON_EMISSIONS_ID = 0x0021;
    /** Roll角速度[专用](0.1dps) **/
    private static final int ROLL_ANGULAR_VELOCITY_ID = 0x0022;
    /** Pitch角速度[专用](0.1dps) **/
    private static final int PITCH_ANGULAR_VELOCITY_ID = 0x0023;
    /** Yaw角速度[专用](0.1dps) **/
    private static final int YAW_ANGULAR_VELOCITY_ID = 0x0024;
    /** 累计里程数据,OBD插入车辆开始统计的里程(米) */
    private static final int ACCUMULATED_MILEAGE_AFTER_INSTALL_ID = 0x0025;

    private static final Map<Integer, BiFunction<AttachInfo, Position, Position>> ATTACH_FUNCTION = new HashMap<>();
    private static final BiFunction<AttachInfo, Position, Position> DEFAULT_FUNCTION = (attachInfo, position) -> position;

    static {
        ATTACH_FUNCTION.put(TOTAL_MILEAGE_ID, PositionBasicDataAttachParser::parseTotalMileage);
        ATTACH_FUNCTION.put(VEHICLE_STATUS_ID, PositionBasicDataAttachParser::parseVehicleStatus);
        ATTACH_FUNCTION.put(VEHICLE_VOLTAGE_ID, PositionBasicDataAttachParser::parseVehicleVoltage);
        ATTACH_FUNCTION.put(TERMINAL_BUILT_IN_BATTERY_VOLTAGE_ID, PositionBasicDataAttachParser::parseTerminalBuiltInBatteryVoltage);
        ATTACH_FUNCTION.put(ACCUMULATED_MILEAGE_AFTER_INSTALL_ID, PositionBasicDataAttachParser::parseAccumulatedMileageAfterInstall);
    }

    public static BiFunction<AttachInfo, Position, Position> getFunction(Integer attachId) {
        return ATTACH_FUNCTION.getOrDefault(attachId, DEFAULT_FUNCTION);
    }

    private static Position parseTotalMileage(AttachInfo attachInfo, Position position) {
        byte[] infoData = attachInfo.getInfoData();
        ByteBuf byteBuf = null;
        try {
            byteBuf = Unpooled.copiedBuffer(infoData);
            short mileageType = byteBuf.getUnsignedByte(TotalMileageType.MILEAGE_TYPE_INDEX);
            TotalMileageType totalMileageType = TotalMileageType.getById(mileageType);
            if (Objects.nonNull(totalMileageType)) {
                position.getExDataMap().put(totalMileageType.getExDataKey(), Objects.toString(byteBuf.getUnsignedInt(TotalMileageType.MILEAGE_INDEX)));
            }
        } finally {
            ReferenceCountUtil.release(byteBuf);
        }

        return position;
    }

    private enum TotalMileageType {
        /** GPS总里程(累计) **/
        GPS((short) 0x01, LocationEumDef.EXT_GPS_MILEAGE),
        /** 其他1[J1939里程算法1] **/
        J1939_1((short)0x02, LocationEumDef.EXT_J1939_MILEAGE_1),
        /** 其他2[J1939里程算法2] **/
        J1939_2((short)0x03, LocationEumDef.EXT_J1939_MILEAGE_2),
        /** 其他3[J1939里程算法3] **/
        J1939_3((short)0x04, LocationEumDef.EXT_J1939_MILEAGE_3),
        /** 其他4[J1939里程算法4] **/
        J1939_4((short)0x05, LocationEumDef.EXT_J1939_MILEAGE_4),
        /** 其他5[J1939里程算法5] **/
        J1939_5((short)0x06, LocationEumDef.EXT_J1939_MILEAGE_5),
        /** OBD仪表里程 **/
        OBD_METER((short)0x07, LocationEumDef.EXT_OBD_METER_MILEAGE),
        /** OBD速度里程 **/
        OBD_SPEED((short)0x08, LocationEumDef.EXT_OBD_SPEED_MILEAGE),
        /** 其他6[J1939里程算法6] **/
        J1939_6((short)0x09, LocationEumDef.EXT_J1939_MILEAGE_6),
        /** 其他7[J1939里程算法7] **/
        J1939_7((short)0x0A, LocationEumDef.EXT_J1939_MILEAGE_7),
        /** 其他8[J1939里程算法8] **/
        J1939_8((short)0x0B, LocationEumDef.EXT_J1939_MILEAGE_8),
        /** 其他9[J1939里程算法9] **/
        J1939_9((short)0x0C, LocationEumDef.EXT_J1939_MILEAGE_9);

        private static final int MILEAGE_TYPE_INDEX = 0;
        private static final int MILEAGE_TYPE_LENGTH = 1;
        private static final int MILEAGE_INDEX = MILEAGE_TYPE_INDEX + MILEAGE_TYPE_LENGTH;

        private final short typeId;
        private final String exDataKey;

        TotalMileageType(short typeId, String exDataKey) {
            this.typeId = typeId;
            this.exDataKey = exDataKey;
        }

        private short getTypeId() {
            return typeId;
        }

        private String getExDataKey() {
            return exDataKey;
        }

        private static TotalMileageType getById(short typeId) {
            for (TotalMileageType value : TotalMileageType.values()) {
                if (value.typeId == typeId) {
                    return value;
                }
            }
            return null;
        }
    }

    private static Position parseVehicleStatus(AttachInfo attachInfo, Position position) {
        return PositionVehicleStatusAttachParser.parse(attachInfo, position);
    }

    private static Position parseVehicleVoltage(AttachInfo attachInfo, Position position) {
        int mv = BitOperator.byteToInteger(attachInfo.getInfoData()) * 100;
        position.getExDataMap().put(LocationEumDef.Ext_Voltage, Objects.toString(mv));
        return position;
    }

    /**
     * 终端内置电池电压
     * (单位 0.1V -- S722L的为0.01V)
     * <p>
     * S722L终端内置电池电压与其他型号不同处理，查看：
     * {@link PositionParser#postHandle(Position, Terminal)}
     *
     * @param attachInfo 拓展项
     * @param position 定位信息
     * @return 定位信息
     */
    private static Position parseTerminalBuiltInBatteryVoltage(AttachInfo attachInfo, Position position) {
        int mv = BitOperator.byteToInteger(attachInfo.getInfoData()) * 100;
        position.getExDataMap().put(LocationEumDef.Ext_Back_Up_Voltage, Objects.toString(mv));
        return position;
    }

    private static Position parseAccumulatedMileageAfterInstall(AttachInfo attachInfo, Position position) {
        byte[] infoData = attachInfo.getInfoData();
        ByteBuf byteBuf = null;
        try {
            byteBuf = Unpooled.copiedBuffer(infoData);
            short mileageType = byteBuf.getUnsignedByte(AccumulatedMileageAfterInstallType.MILEAGE_TYPE_INDEX);
            AccumulatedMileageAfterInstallType accumulatedMileageAfterInstallType = AccumulatedMileageAfterInstallType.getById(mileageType);
            if (Objects.nonNull(accumulatedMileageAfterInstallType)) {
                position.getExDataMap().put(accumulatedMileageAfterInstallType.getExDataKey(), Objects.toString(byteBuf.getUnsignedInt(AccumulatedMileageAfterInstallType.MILEAGE_INDEX)));
            }
        } finally {
            ReferenceCountUtil.release(byteBuf);
        }

        return position;
    }

    private enum AccumulatedMileageAfterInstallType {
        /** GPS速度累计里程 **/
        GPS((short) 0x01, LocationEumDef.EXT_GPS_ACCUMULATED_MILEAGE),
        /** OBD速度累计里程 **/
        OBD_SPEED((short)0x02, LocationEumDef.EXT_OBD_SPEED_ACCUMULATED_MILEAGE),
        /** OBD仪表累计里程 **/
        OBD_METER((short)0x03, LocationEumDef.EXT_OBD_METER_ACCUMULATED_MILEAGE);

        private static final int MILEAGE_TYPE_INDEX = 0;
        private static final int MILEAGE_TYPE_LENGTH = 1;
        private static final int MILEAGE_INDEX = MILEAGE_TYPE_INDEX + MILEAGE_TYPE_LENGTH;

        private final short typeId;
        private final String exDataKey;

        AccumulatedMileageAfterInstallType(short typeId, String exDataKey) {
            this.typeId = typeId;
            this.exDataKey = exDataKey;
        }

        private short getTypeId() {
            return typeId;
        }

        private String getExDataKey() {
            return exDataKey;
        }

        private static AccumulatedMileageAfterInstallType getById(short typeId) {
            for (AccumulatedMileageAfterInstallType value : AccumulatedMileageAfterInstallType.values()) {
                if (value.typeId == typeId) {
                    return value;
                }
            }
            return null;
        }
    }
}
