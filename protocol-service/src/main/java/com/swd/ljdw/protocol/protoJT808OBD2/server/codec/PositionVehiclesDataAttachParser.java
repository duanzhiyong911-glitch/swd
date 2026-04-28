package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.pojo.AttachInfo;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.util.BitOperator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;

/**
 * @author LSY
 * @since 2023/4/12
 */
public class PositionVehiclesDataAttachParser {
    /** 进气歧管绝对压力(kPa) Manifold Absolute Pressure -- 货车使用, 和0x60B0不会同时上 */
    private static final int MAP_ID_50B0 = 0x50B0;
    /** 故障码个数 Diagnostic Trouble Code Count */
    private static final int DTC_CNT_ID = 0x6010;
    /** 故障码状态 “0”代表未点亮，“1”代表点亮。 Diagnostic Trouble Code Status -- 目前轿车专用 */
    private static final int DTC_STAT_ID = 0x6014;
    /** 发动机负荷计算值(%) Calculated Load Value -- 目前轿车专用 */
    private static final int CLV_ID = 0x6040;
    /** 冷却液温度(°C) Engine Coolant Temperature */
    private static final int ECT_ID = 0x6050;
    /** 长期燃油修正(%) Long Term -- 目前轿车专用 */
    private static final int LT_ID = 0x6070;
    /** 进气歧管绝对压力(kPa) Manifold Absolute Pressure */
    private static final int MAP_ID_60B0 = 0x60B0;
    /** 转速(rpm) Rotation Per Minute */
    private static final int RPM_ID = 0x60C0;
    /** 第一缸点火正时提前角(%) Ignition Advance Angle -- 目前轿车专用 */
    private static final int IAA_1_ID = 0x60E0;
    /** 进气温度(°C) Intake Air Temperature */
    private static final int IAT_ID = 0x60F0;
    /** 绝对节气门位置(%) Throttle Positioner -- 目前轿车专用 */
    private static final int TP_ID = 0x6110;
    /** 剩余油量(% L) 显示值为上传值/10 */
    private static final int OIL_ID = 0x62F0;
    /** 大气压力(kPa) Barometric Pressure */
    private static final int BARO_ID = 0x6330;
    /** 环境温度(°C) Ambient Temperature */
    private static final int AT_ID = 0x6460;

    /** 温度偏移量 */
    private static final int TEMPERATURE_OFFSET = -40;
    /** 点火正时提前角偏移量 */
    private static final int IAA_OFFSET = -64;
    private static final BigDecimal IAA_OFFSET_BD = BigDecimal.valueOf(IAA_OFFSET);
    /** 油量掩码 */
    private static final int OIL_TYPE_MASK = 0x8000;
    /** 油量掩码 */
    private static final int OIL_MASK = ~OIL_TYPE_MASK;
    /** 小数位数 */
    private static final int SCALE_1 = 1;

    private static final Map<Integer, BiFunction<AttachInfo, Position, Position>> ATTACH_FUNCTION = new HashMap<>();
    private static final BiFunction<AttachInfo, Position, Position> DEFAULT_FUNCTION = (attachInfo, position) -> position;

    static {
        ATTACH_FUNCTION.put(MAP_ID_50B0, PositionVehiclesDataAttachParser::parseManifoldAbsolutePressure);
        ATTACH_FUNCTION.put(DTC_CNT_ID, PositionVehiclesDataAttachParser::parseDiagnosticTroubleCodeCount);
        ATTACH_FUNCTION.put(DTC_STAT_ID, PositionVehiclesDataAttachParser::parseDiagnosticTroubleCodeStatus);
        ATTACH_FUNCTION.put(CLV_ID, PositionVehiclesDataAttachParser::parseCalculatedLoadValue);
        ATTACH_FUNCTION.put(ECT_ID, PositionVehiclesDataAttachParser::parseEngineCoolantTemperature);
        ATTACH_FUNCTION.put(LT_ID, PositionVehiclesDataAttachParser::parseLongTerm);
        ATTACH_FUNCTION.put(MAP_ID_60B0, PositionVehiclesDataAttachParser::parseManifoldAbsolutePressure);
        ATTACH_FUNCTION.put(RPM_ID, PositionVehiclesDataAttachParser::parseRotationPerMinute);
        ATTACH_FUNCTION.put(IAA_1_ID, PositionVehiclesDataAttachParser::parseIgnitionAdvanceAngle1);
        ATTACH_FUNCTION.put(IAT_ID, PositionVehiclesDataAttachParser::parseIntakeAirTemperature);
        ATTACH_FUNCTION.put(TP_ID, PositionVehiclesDataAttachParser::parseThrottlePositioner);
        ATTACH_FUNCTION.put(OIL_ID, PositionVehiclesDataAttachParser::parseOil);
        ATTACH_FUNCTION.put(BARO_ID, PositionVehiclesDataAttachParser::parseBarometricPressure);
        ATTACH_FUNCTION.put(AT_ID, PositionVehiclesDataAttachParser::parseAmbientTemperature);
    }

    public static BiFunction<AttachInfo, Position, Position> getFunction(Integer attachId) {
        return ATTACH_FUNCTION.getOrDefault(attachId, DEFAULT_FUNCTION);
    }

    public static Position parseDiagnosticTroubleCodeCount(AttachInfo attachInfo, Position position) {
        int cnt = BitOperator.byteToInteger(attachInfo.getInfoData());
        position.getExDataMap().put(LocationEumDef.EXT_DTC_CNT, Objects.toString(cnt));
        return position;
    }

    public static Position parseDiagnosticTroubleCodeStatus(AttachInfo attachInfo, Position position) {
        int stat = BitOperator.byteToInteger(attachInfo.getInfoData());
        position.getExDataMap().put(LocationEumDef.EXT_DTC_STAT, Objects.toString(stat));
        return position;
    }

    public static Position parseCalculatedLoadValue(AttachInfo attachInfo, Position position) {
        int value = BitOperator.byteToInteger(attachInfo.getInfoData());
        position.getExDataMap().put(LocationEumDef.EXT_CLV, Objects.toString(value));
        return position;
    }

    public static Position parseEngineCoolantTemperature(AttachInfo attachInfo, Position position) {
        int value = BitOperator.byteToInteger(attachInfo.getInfoData()) + TEMPERATURE_OFFSET;
        position.getExDataMap().put(LocationEumDef.EXT_ECT, Objects.toString(value));
        return position;
    }

    public static Position parseLongTerm(AttachInfo attachInfo, Position position) {
        String plainString = BigDecimal.valueOf(BitOperator.byteToInteger(attachInfo.getInfoData()))
                .divide(BigDecimal.TEN, SCALE_1, RoundingMode.HALF_UP)
                .toPlainString();
        position.getExDataMap().put(LocationEumDef.EXT_LT, plainString);
        return position;
    }

    public static Position parseManifoldAbsolutePressure(AttachInfo attachInfo, Position position) {
        int value = BitOperator.byteToInteger(attachInfo.getInfoData());
        position.getExDataMap().put(LocationEumDef.EXT_MAP, Objects.toString(value));
        return position;
    }

    public static Position parseRotationPerMinute(AttachInfo attachInfo, Position position) {
        int value = BitOperator.byteToInteger(attachInfo.getInfoData());
        position.getExDataMap().put(LocationEumDef.EXT_RPM, Objects.toString(value));
        return position;
    }

    public static Position parseIgnitionAdvanceAngle1(AttachInfo attachInfo, Position position) {
        String plainString = BigDecimal.valueOf(BitOperator.byteToInteger(attachInfo.getInfoData()))
                .divide(BigDecimal.TEN, SCALE_1, RoundingMode.HALF_UP)
                .add(IAA_OFFSET_BD)
                .toPlainString();
        position.getExDataMap().put(LocationEumDef.EXT_IAA_1, plainString);
        return position;
    }

    public static Position parseIntakeAirTemperature(AttachInfo attachInfo, Position position) {
        int value = BitOperator.byteToInteger(attachInfo.getInfoData()) + TEMPERATURE_OFFSET;
        position.getExDataMap().put(LocationEumDef.EXT_IAT, Objects.toString(value));
        return position;
    }

    public static Position parseThrottlePositioner(AttachInfo attachInfo, Position position) {
        String plainString = BigDecimal.valueOf(BitOperator.byteToInteger(attachInfo.getInfoData()))
                .divide(BigDecimal.TEN, SCALE_1, RoundingMode.HALF_UP)
                .toPlainString();
        position.getExDataMap().put(LocationEumDef.EXT_TP, plainString);
        return position;
    }

    public static Position parseOil(AttachInfo attachInfo, Position position) {
        int upload = BitOperator.byteToInteger(attachInfo.getInfoData());
        int type = upload & OIL_TYPE_MASK;
        String plainString = BigDecimal.valueOf(upload & OIL_MASK)
                .divide(BigDecimal.TEN, SCALE_1, RoundingMode.HALF_UP)
                .toPlainString();
        if (OilType.isPercent(type)) {
            position.getExDataMap().put(LocationEumDef.Ext_Oil_Percent, plainString);
        } else {
            position.getExDataMap().put(LocationEumDef.Ext_Oil_Volum, plainString);
        }
        return position;
    }

    public static Position parseBarometricPressure(AttachInfo attachInfo, Position position) {
        int value = BitOperator.byteToInteger(attachInfo.getInfoData());
        position.getExDataMap().put(LocationEumDef.EXT_BARO, Objects.toString(value));
        return position;
    }

    public static Position parseAmbientTemperature(AttachInfo attachInfo, Position position) {
        int value = BitOperator.byteToInteger(attachInfo.getInfoData()) + TEMPERATURE_OFFSET;
        position.getExDataMap().put(LocationEumDef.EXT_AT, Objects.toString(value));
        return position;
    }

    /**
     * 油量类型
     */
    enum OilType {
        /** 百分比 */
        PERCENT(0),
        /** 容量 */
        VOLUME(1);

        /** 类型编码 */
        private final int code;

        OilType(int code) {
            this.code = code;
        }

        static boolean isPercent(int code) {
            return PERCENT.code == code;
        }
    }
}
