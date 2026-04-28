package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.pojo.AttachInfo;
import com.swd.ljdw.protocol.pojo.Position;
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
 * @since 2022/11/14
 */
public class PositionEnergyVehicleDataAttachParser {
    /** 续航里程 （1/10km） */
    private static final int ENDURANCE_MILEAGE_ID = 0x7001;
    /** 车辆电量 （%） */
    private static final int VEHICLE_POWER_PERCENT_ID = 0x7002;
    /** 车速 （km/h） */
    private static final int SPEED_ID = 0x7003;
    /**
     * 充电状态
     * 0x0 初始值
     * 0x1 未充电
     * 0x2 交流充电中
     * 0x3 直流充电中
     * 0x4 充电完成
     * 0x5 无效值
     * 0x6 无效值
     * 0x7 无效值
     */
    private static final int CHANGE_STATUS_ID = 0x7004;
    /**
     * 充电桩状态
     * 0x00 未插入
     * 0x01 插入
     */
    private static final int CHARGING_PILE_STATUS_ID = 0x7005;
    /** 动力电池充放电电流 （0.01A） */
    private static final int CHARGING_AND_DISCHARGING_CURRENT_ID = 0x7006;
    /** 单体电芯最高电压 （0.001V） */
    private static final int BATTERY_MAX_VOLTAGE_ID = 0x7007;
    /** 单体电芯最低电压 （0.001V） */
    private static final int BATTERY_MIN_VOLTAGE_ID = 0x7008;
    /** 驱动电机当前转速 （Rpm） */
    private static final int ROTATIONAL_SPEED_ID = 0x7009;
    /** 驱动电机当前转矩 （Nm） */
    private static final int TORQUE_ID = 0x700a;
    /** 驱动电机当前温度 （°C 上传值减去40） */
    private static final int TEMPERATURE_ID = 0x700b;
    /** 直流母线电压 （0.001V） */
    private static final int DC_BUS_VOLTAGE_ID = 0x700c;
    /** 直流母线电流 （0.01A） */
    private static final int DC_BUS_CURRENT_ID = 0x700d;
    /** 动力电池可用能量 （0.01Kwh） */
    private static final int AVAILABLE_ENERGY_ID = 0x700e;
    /** 动力电池总电压 （0.01V） */
    private static final int AVAILABLE_VOLTAGE_ID = 0x700f;
    /** 1号单体电池电压 （V） */
    private static final int BATTERY_1_VOLTAGE_ID = 0x7021;
    /** 2号单体电池电压 （V） */
    private static final int BATTERY_2_VOLTAGE_ID = 0x7022;
    /** 3号单体电池电压 （V） */
    private static final int BATTERY_3_VOLTAGE_ID = 0x7023;
    /** 4号单体电池电压 （V） */
    private static final int BATTERY_4_VOLTAGE_ID = 0x7024;
    /** 5号单体电池电压 （V） */
    private static final int BATTERY_5_VOLTAGE_ID = 0x7025;
    /** 6号单体电池电压 （V） */
    private static final int BATTERY_6_VOLTAGE_ID = 0x7026;
    /** 7号单体电池电压 （V） */
    private static final int BATTERY_7_VOLTAGE_ID = 0x7027;
    /** 8号单体电池电压 （V） */
    private static final int BATTERY_8_VOLTAGE_ID = 0x7028;
    /** 9号单体电池电压 （V） */
    private static final int BATTERY_9_VOLTAGE_ID = 0x7029;
    /** 10号单体电池电压 （V） */
    private static final int BATTERY_10_VOLTAGE_ID = 0x702a;

    private static final Map<Integer, BiFunction<AttachInfo, Position, Position>> ATTACH_FUNCTION = new HashMap<>();
    private static final BiFunction<AttachInfo, Position, Position> DEFAULT_FUNCTION = (attachInfo, position) -> position;

    private static final int MOTOR_TEMPERATURE_OFFSET = 40;

    private static final String DEFAULT_VEHICLE_VOLTAGE = "0";

    static {
        ATTACH_FUNCTION.put(ENDURANCE_MILEAGE_ID, PositionEnergyVehicleDataAttachParser::parseEnduranceMileage);
        ATTACH_FUNCTION.put(VEHICLE_POWER_PERCENT_ID, PositionEnergyVehicleDataAttachParser::parseVehiclePowerPercent);
        ATTACH_FUNCTION.put(CHANGE_STATUS_ID, PositionEnergyVehicleDataAttachParser::parseChargingStatus);
        ATTACH_FUNCTION.put(CHARGING_AND_DISCHARGING_CURRENT_ID, PositionEnergyVehicleDataAttachParser::parseChargingAndDischargingCurrent);
        ATTACH_FUNCTION.put(ROTATIONAL_SPEED_ID, PositionEnergyVehicleDataAttachParser::parseRotationalSpeed);
        ATTACH_FUNCTION.put(TEMPERATURE_ID, PositionEnergyVehicleDataAttachParser::parseTemperature);
        ATTACH_FUNCTION.put(AVAILABLE_VOLTAGE_ID, PositionEnergyVehicleDataAttachParser::parseBatteryVoltage);
    }

    public static BiFunction<AttachInfo, Position, Position> getFunction(Integer attachId) {
        return ATTACH_FUNCTION.getOrDefault(attachId, DEFAULT_FUNCTION);
    }

    private static Position parseEnduranceMileage(AttachInfo attachInfo, Position position) {
        int enduranceMileage = BitOperator.byteToInteger(attachInfo.getInfoData()) * 100;
        position.getExDataMap().put(LocationEumDef.EXT_ENDURANCE_MILEAGE, Objects.toString(enduranceMileage));
        return position;
    }

    private static Position parseVehiclePowerPercent(AttachInfo attachInfo, Position position) {
        int vehiclePowerPercent = BitOperator.byteToInteger(attachInfo.getInfoData());
        position.getExDataMap().put(LocationEumDef.EXT_VEHICLE_POWER_PERCENT, Objects.toString(vehiclePowerPercent));
        return position;
    }

    private static Position parseChargingStatus(AttachInfo attachInfo, Position position) {
        byte[] infoData = attachInfo.getInfoData();
        ByteBuf byteBuf = null;
        try {
            byteBuf = Unpooled.copiedBuffer(infoData);
            short value = byteBuf.getUnsignedByte(ChargingStatus.START_INDEX);
            ChargingStatus chargingStatus = ChargingStatus.getByValue(value);
            if (Objects.nonNull(chargingStatus)) {
                position.getExDataMap().put(LocationEumDef.EXT_TERMINAL_CHARGING_STATUS, chargingStatus.getChargingStatus());
            }
        } finally {
            ReferenceCountUtil.release(byteBuf);
        }

        return position;
    }

    private enum ChargingStatus{
        INIT((short) 0x00, LocationEumDef.EXT_CHARGING_STATUS_INIT),
        NOT_CHARGING((short) 0x01, LocationEumDef.EXT_CHARGING_STATUS_NOT_CHARGING),
        AC_CHARGING((short) 0x02, LocationEumDef.EXT_CHARGING_STATUS_AC_CHARGING),
        DC_CHARGING((short) 0x03, LocationEumDef.EXT_CHARGING_STATUS_DC_CHARGING),
        CHARGE_COMPLETE((short) 0x04, LocationEumDef.EXT_CHARGING_STATUS_CHARGE_COMPLETE),
        INVALID_5((short) 0x05, LocationEumDef.EXT_CHARGING_STATUS_INVALID),
        INVALID_6((short) 0x06, LocationEumDef.EXT_CHARGING_STATUS_INVALID),
        INVALID_7((short) 0x07, LocationEumDef.EXT_CHARGING_STATUS_INVALID);

        private final short value;
        private final String chargingStatus;

        private static final int START_INDEX = 0;

        ChargingStatus(short value, String chargingStatus) {
            this.value = value;
            this.chargingStatus = chargingStatus;
        }

        public short getValue() {
            return value;
        }

        public String getChargingStatus() {
            return chargingStatus;
        }

        private static ChargingStatus getByValue(short value) {
            for (ChargingStatus chargingStatus : ChargingStatus.values()) {
                if (chargingStatus.getValue() == value) {
                    return chargingStatus;
                }
            }
            return null;
        }
    }

    private static Position parseChargingAndDischargingCurrent(AttachInfo attachInfo, Position position) {
        int chargingAndDischargingCurrent = BitOperator.byteToInteger(attachInfo.getInfoData()) * 10;
        position.getExDataMap().put(LocationEumDef.EXT_CHARGING_AND_DISCHARGING_CURRENT, Objects.toString(chargingAndDischargingCurrent));
        return position;
    }

    private static Position parseRotationalSpeed(AttachInfo attachInfo, Position position) {
        int rotationalSpeed = BitOperator.byteToInteger(attachInfo.getInfoData());
        position.getExDataMap().put(LocationEumDef.EXT_ROTATIONAL_SPEED, Objects.toString(rotationalSpeed));
        return position;
    }

    private static Position parseTemperature(AttachInfo attachInfo, Position position) {
        int temperature = BitOperator.byteToInteger(attachInfo.getInfoData()) - MOTOR_TEMPERATURE_OFFSET;
        position.getExDataMap().put(LocationEumDef.EXT_MOTOR_TEMPERATURE, Objects.toString(temperature));
        return position;
    }

    private static Position parseBatteryVoltage(AttachInfo attachInfo, Position position) {
        int voltage = BitOperator.byteToInteger(attachInfo.getInfoData()) * 10;
        position.getExDataMap().put(LocationEumDef.EXT_VEHICLE_VOLTAGE, Objects.toString(voltage));
        return position;
    }
}
