package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.constant.AlarmTypeConstant;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.pojo.AttachInfo;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.Terminal;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.util.ReferenceCountUtil;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;

/**
 * 苏标 0X70 激烈架势报警解析器
 * @author xJh
 * @date 2025/7/18
 **/
@Slf4j
public class PositionHDAlarmParser {
    /** 报警ID */
    private static final int ALARM_ID_INDEX = 0;
    private static final int ALARM_ID_LENGTH = 4;
    /** 标示状态 */
    private static final int FLAG_INDEX = ALARM_ID_INDEX + ALARM_ID_LENGTH;
    private static final int FLAG_LENGTH = 1;
    /** 报警/事件类型 */
    private static final int TYPE_INDEX = FLAG_INDEX + FLAG_LENGTH;
    private static final int TYPE_LENGTH = 1;
    /** 报警时间阈值 */
    private static final int TIME_THRESHOLD_INDEX = TYPE_INDEX + TYPE_LENGTH;
    private static final int TIME_THRESHOLD_LENGTH = 2;
    /** 报警阈值1 */
    private static final int THRESHOLD1_INDEX = TIME_THRESHOLD_INDEX + TIME_THRESHOLD_LENGTH;
    private static final int THRESHOLD1_LENGTH = 2;
    /** 报警阈值2 */
    private static final int THRESHOLD2_INDEX = THRESHOLD1_INDEX + THRESHOLD1_LENGTH;
    private static final int THRESHOLD2_LENGTH = 2;
    /** 车速 */
    private static final int SPEED_INDEX = THRESHOLD2_INDEX + THRESHOLD2_LENGTH;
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
        // 仅支持HD报警功能的设备型号才进行解析
        if (!isSupportHDAlarm(typeByImei)) {
            return position;
        }

        byte[] infoData = attachInfo.getInfoData();
        ByteBuf byteBuf = null;
        try {
            byteBuf = Unpooled.copiedBuffer(infoData);
            // 解析报警ID
            long alarmId = byteBuf.getUnsignedInt(ALARM_ID_INDEX);

            // 解析标识状态
            short flag = byteBuf.getUnsignedByte(FLAG_INDEX);

            // 解析报警/事件类型
            short type = byteBuf.getUnsignedByte(TYPE_INDEX);
            HDAlarmType hdAlarmType = HDAlarmType.getByType(type);

            if (Objects.nonNull(hdAlarmType)) {
                // 解析报警时间阈值
                int timeThreshold = byteBuf.getUnsignedShort(TIME_THRESHOLD_INDEX);

                // 解析报警阈值1和阈值2
                int threshold1 = byteBuf.getUnsignedShort(THRESHOLD1_INDEX);
                int threshold2 = byteBuf.getUnsignedShort(THRESHOLD2_INDEX);

                // 解析车速
                short speed = byteBuf.getUnsignedByte(SPEED_INDEX);

                // 解析高程
                int altitude = byteBuf.getUnsignedShort(ALTITUDE_INDEX);

                // 解析纬度(仅做调试使用)
                long latitude = byteBuf.getUnsignedInt(LAT_INDEX);

                // 解析经度(仅做调试使用)
                long longitude = byteBuf.getUnsignedInt(LON_INDEX);

                // 解析日期时间 YY-MM-DD-hh-mm-ss（GMT+8 时间）
                byte[] dateTime = new byte[DATE_LENGTH];
                byteBuf.getBytes(DATE_INDEX, dateTime);

                // 解析车辆状态
                int vehicleStatus = byteBuf.getUnsignedShort(STATUS_INDEX);

                // 解析报警标识号
                String alarmIdentity = ByteBufUtil.hexDump(byteBuf, ALARM_IDENTITY_INDEX, ALARM_IDENTITY_LENGTH);

                //添加报警类型
                position.getAlarmSet().add(hdAlarmType.getAlarmType());


                // 按需： 保存解析出的参数到扩展数据
                // position.getExDataMap().put("HDAlarmTimeThreshold_" + hdAlarmType.getAlarmType(), String.valueOf(timeThreshold));


                // 用于调试
//                System.out.println("HD报警解析结果:");
//                System.out.println("  报警ID: " + alarmId);
//                System.out.println("  标识状态: " + flag);
//                System.out.println("  报警类型: " + hdAlarmType + " (0x" + Integer.toHexString(type) + ")");
//                System.out.println("  时间阈值: " + timeThreshold + "秒");
//                System.out.println("  报警阈值1: " + threshold1);
//                System.out.println("  报警阈值2: " + threshold2);
//                System.out.println("  车速: " + speed + "km/h");
//                System.out.println("  高程: " + altitude + "m");
//                System.out.println("  纬度: " + (latitude / 1000000.0) + "°");
//                System.out.println("  经度: " + (longitude / 1000000.0) + "°");
//                System.out.println("  日期时间: " + ByteBufUtil.hexDump(dateTime));
//                System.out.println("  车辆状态: 0x" + Integer.toHexString(vehicleStatus));
//                System.out.println("  报警标识号: " + alarmIdentity);
            }
        } finally {
            ReferenceCountUtil.release(byteBuf);
        }

        return position;
    }


    @Getter
    private enum HDAlarmType {
        /** 急加速报警 */
        RAPID_ACCELERATION((short)0x01, "急加速报警"),
        /** 急减速报警 */
        RAPID_DECELERATION((short)0x02, "急减速报警"),
        /** 急转弯报警 */
        SHARP_TURN((short)0x03, "急转弯报警"),
        /** 怠速报警 */
        IDLE_ALARM((short)0x04, "怠速报警"),
        /** 异常熄火报警 */
        ABNORMAL_SHUTDOWN((short)0x05, "异常熄火报警"),
        /** 空挡滑行报警 */
        NEUTRAL_SLIDING((short)0x06, "空挡滑行报警"),
        /** 发动机超转报警 */
        ENGINE_OVERSPEED((short)0x07, "发动机超转报警");

        private short type;
        private String description;

        public int getAlarmType() {
            switch (this) {
                //急加速
                case RAPID_ACCELERATION:
                    return AlarmTypeConstant.ALARM_TYPE_ACCELERATION;
                case RAPID_DECELERATION:
                    return AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN;
                case SHARP_TURN:
                    return AlarmTypeConstant.ALARM_TYPE_SHARP_TURN;
                default:
                    return AlarmTypeConstant.ALARM_TYPE_UN_KNOW;
            }
        }

        HDAlarmType(short type, String description) {
            this.type = type;
            this.description = description;
        }

        private static HDAlarmType getByType(short type) {
            for (HDAlarmType value : HDAlarmType.values()) {
                if (value.type == type) {
                    return value;
                }
            }
            return null;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * 判断设备型号是否支持HD报警功能
     * @param terminal 终端设备信息
     *
     */
    private static boolean isSupportHDAlarm(Terminal terminal) {
        if (terminal == null) {
            return false;
        }
        Integer machineTypeId = terminal.getMachineTypeId();
        if (machineTypeId == null) {
            log.warn("终端设备 {} 的 machineTypeId 为空，无法判断是否支持HD报警功能", terminal.getImei());
            return false;
        }
        return Arrays.asList(MachineTypeEnum.V5Pro.getMachineTypeId(),MachineTypeEnum.V7PRO.getMachineTypeId(),
                MachineTypeEnum.V8PRO.getMachineTypeId(),MachineTypeEnum.V6PRO.getMachineTypeId()).contains(machineTypeId);


    }
}
