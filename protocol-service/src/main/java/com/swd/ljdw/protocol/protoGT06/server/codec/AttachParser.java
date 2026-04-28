package com.swd.ljdw.protocol.protoGT06.server.codec;

import cn.hutool.core.util.StrUtil;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.pojo.AttachInfo;
import com.swd.ljdw.protocol.pojo.TerminalStatus;
import com.swd.ljdw.protocol.util.BitOperator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;

/**
 * @author zcone
 */
public class AttachParser {

    /** 转速(rpm) Rotation Per Minute */
    private static final int RPM_ID = 0x01;
    /** 车速(Km/h) Kilometres Per Hour */
    private static final int SPEED_ID = 0x02;
    /** 剩余油量(% L) 显示值为上传值/10 */
    private static final int OIL_ID = 0x03;
    /** 冷却液温度(°C) Engine Coolant Temperature */
    private static final int ECT_ID = 0x04;
    /** 进气温度(°C) Intake Air Temperature */
    private static final int IAT_ID = 0x05;
    /** 进气（歧管绝对）压力(kPa) Manifold Absolute Pressure */
    private static final int MAP_ID = 0x06;
    /** 大气压力(kPa) Barometric Pressure */
    private static final int BP_ID = 0x07;
    /** 环境温度(°C) Ambient Temperature */
    private static final int AT_ID = 0x08;
    /** 加速踏板位置（油门踏板）(%) Accelerator Pedal Position */
    private static final int APP_ID = 0x09;
    /** 燃油压力(kPa) Fuel Pressure */
    private static final int FP_ID = 0x0A;
    /** 故障码个数 Diagnostic Trouble Code Count */
    private static final int DTC_CNT_ID = 0x0B;
    /** 离合器开关 Clutch Switch */
    private static final int CS_ID = 0x0C;
    /** 制动刹车开关 Brake Switch */
    private static final int BS_ID = 0x0D;
    /** 驻车刹车开关 Parking Brake Switch */
    private static final int PBS_ID = 0x0E;
    /** 节流阀位置(%) Throttle Position */
    private static final int TP_ID = 0x0F;
    /** 油料使用率(L/h) Fuel Usage Rate */
    private static final int FUR_ID = 0x10;
    /** 燃油温度(°C) Fuel Temperature */
    private static final int FT_ID = 0x11;
    /** 机油温度(°C) Oil Temperature */
    private static final int OT_ID = 0x12;
    /** 发动机润滑油压力(kPa) Engine Oil Pressure */
    private static final int EOP_ID = 0x13;
    /** 制动器踏板位置(%) Brake Pedal Position */
    private static final int BPP_ID = 0x14;
    /** 空气流量(g/s) Air Flow */
    private static final int AF_ID = 0x15;
    /** 发动机净输出扭矩(%) Net Engine Output Torque */
    private static final int NEOT_ID = 0x16;
    /** 摩擦扭矩(%) Frictional torque */
    private static final int FRI_TOR_ID = 0x17;
    /** SCR上游NOx传感器输出值(ppm) SCR upstream sensor output */
    private static final int SRC_UP_ID = 0x18;
    /** SCR下游NOx传感器输出值(ppm) SCR downstream sensor output */
    private static final int SRC_DOWN_ID = 0x19;
    /** 反应剂余量(%) Reactant balance */
    private static final int RB_ID = 0x1A;
    /** 进气量(Kg/h) Air intake */
    private static final int AI_ID = 0x1B;
    /** SCR入口温度(°C) SCR inlet temperature */
    private static final int SRC_IN_ID = 0x1C;
    /** SCR出口温度(°C) SCR outlet temperature */
    private static final int SRC_OUT_ID = 0x1D;
    /** DPF压差(kPa) DPF differential pressure */
    private static final int DPF_DP_ID = 0x1E;
    /** 发动机扭矩模式 Engine torque mode */
    private static final int ETM_ID = 0x1F;
    /** 尿素箱温度(°C) Urea tank temperature */
    private static final int UTT_ID = 0x20;
    /** 实际尿素喷射量(ml/h) Actual urea injection volume */
    private static final int AUIV_ID = 0x21;
    /** 累计尿素消耗(g) Cumulative urea consumption */
    private static final int CUC_ID = 0x22;
    /** DPF排气温度(°C) DPF exhaust temperature */
    private static final int DPF_ET_ID = 0x23;
    /** 诊断协议 Diagnostic protocol */
    private static final int DP_ID = 0x24;
    /** MIL状态 MIL status */
    private static final int MIL_ID = 0x25;
    /** 诊断支持状态 Diagnose support status */
    private static final int DSS_ID = 0x26;
    /** 诊断就绪状态 Diagnostic readiness status */
    private static final int DRS_ID = 0x27;
    /** 车辆识别码 VIN */
    private static final int VIN_ID = 0x28;
    /** 软件标定识别号 Software calibration identification number */
    private static final int SCIN_ID = 0x29;
    /** 标定验证码 Calibrate the verification code */
    private static final int CTVC_ID = 0x3A;
    /** IUPR值 IUPR value */
    private static final int UTPR_ID = 0x3B;
    /** 光吸收系数 Optical absorption coefficient */
    private static final int OAC_ID = 0x3C;
    /** 不透光度(0.1%) Opacity */
    private static final int OPACITY_ID = 0x3D;
    /** 颗粒物浓度(Mg/m3) Particulate matter concentration */
    private static final int PMC_ID = 0x3E;
    /** 发动机实时负载(%) Real-time Engine Load */
    private static final int REL_ID = 0x3F;
    /** 冷却剂低液位报警 Low coolant level alarm */
    private static final int LCLA_ID = 0x40;
    /** 发动机机油低报警 Engine oil low alarm */
    private static final int EOLA_ID = 0x41;
    /** 气压报警指示器 Barometric pressure alarm indicator */
    private static final int BPAI_ID = 0x42;
    /** 排气制动开关 Exhaust brake switch */
    private static final int EBS_ID = 0x43;
    /** 总里程(km) Total Mileage */
    private static final int TM_ID = 0x44;
    /** 续航里程(km) Endurance Mileage */
    private static final int EM_ID = 0x45;

    /** 温度偏移量 */
    private static final int TEMPERATURE_OFFSET = -40;
    /** 油量掩码 */
    private static final int OIL_TYPE_MASK = 0x8000;
    /** 油量掩码 */
    private static final int OIL_MASK = ~OIL_TYPE_MASK;
    /** 小数1位数 */
    private static final int SCALE_1 = 1;
    /** 小数2位数 */
    private static final int SCALE_2 = 2;

    private static final Map<Integer, Integer> ATTACH_LENGTH = new HashMap<>();
    private static final Map<Integer, BiFunction<AttachInfo, TerminalStatus, TerminalStatus>> ATTACH_FUNCTION = new HashMap<>();
    private static final BiFunction<AttachInfo, TerminalStatus, TerminalStatus> DEFAULT_FUNCTION = (attachInfo, terminalStatus) -> terminalStatus;

    static {
        // 硬件采用非标准的TLV格式，需要平台按照协议匹配tag对应的字节长度
        ATTACH_LENGTH.put(RPM_ID, 2);
        ATTACH_LENGTH.put(SPEED_ID, 1);
        ATTACH_LENGTH.put(OIL_ID, 2);
        ATTACH_LENGTH.put(ECT_ID, 1);
        ATTACH_LENGTH.put(IAT_ID, 1);
        ATTACH_LENGTH.put(MAP_ID, 1);
        ATTACH_LENGTH.put(FP_ID, 2);
        ATTACH_LENGTH.put(TP_ID, 1);
        ATTACH_LENGTH.put(FUR_ID, 2);
        ATTACH_LENGTH.put(AF_ID, 2);
        ATTACH_LENGTH.put(VIN_ID, 17);
        ATTACH_LENGTH.put(REL_ID, 1);
        ATTACH_LENGTH.put(TM_ID, 4);
        ATTACH_LENGTH.put(EM_ID, 2);

        ATTACH_FUNCTION.put(RPM_ID, AttachParser::parseRotationPerMinute);
        ATTACH_FUNCTION.put(SPEED_ID, AttachParser::parseSpeed);
        ATTACH_FUNCTION.put(OIL_ID, AttachParser::parseOil);
        ATTACH_FUNCTION.put(ECT_ID, AttachParser::parseEngineCoolantTemperature);
        ATTACH_FUNCTION.put(IAT_ID, AttachParser::parseIntakeAirTemperature);
        ATTACH_FUNCTION.put(MAP_ID, AttachParser::parseManifoldAbsolutePressure);
        ATTACH_FUNCTION.put(FP_ID, AttachParser::parseFuelPressure);
        ATTACH_FUNCTION.put(TP_ID, AttachParser::parseThrottlePositioner);
        ATTACH_FUNCTION.put(FUR_ID, AttachParser::parseFuelUsageRate);
        ATTACH_FUNCTION.put(AF_ID, AttachParser::parseAirFlow);
        ATTACH_FUNCTION.put(VIN_ID, AttachParser::parseVin);
        ATTACH_FUNCTION.put(REL_ID, AttachParser::parseRealtimeEngineLoad);
        ATTACH_FUNCTION.put(TM_ID, AttachParser::parseTotalMileage);
        ATTACH_FUNCTION.put(EM_ID, AttachParser::parseEnduranceMileage);
    }

    public static Integer getLength(Integer attachId) {
        return ATTACH_LENGTH.getOrDefault(attachId, 0);
    }

    public static BiFunction<AttachInfo, TerminalStatus, TerminalStatus> getFunction(Integer attachId) {
        return ATTACH_FUNCTION.getOrDefault(attachId, DEFAULT_FUNCTION);
    }

    public static TerminalStatus parseRotationPerMinute(AttachInfo attachInfo, TerminalStatus terminalStatus) {
        int value = BitOperator.byteToInteger(attachInfo.getInfoData());
        terminalStatus.getExDataMap().put(LocationEumDef.EXT_RPM, Objects.toString(value));
        return terminalStatus;
    }

    public static TerminalStatus parseSpeed(AttachInfo attachInfo, TerminalStatus terminalStatus) {
        int value = BitOperator.byteToInteger(attachInfo.getInfoData());
        terminalStatus.getExDataMap().put(LocationEumDef.EXT_SPEED, Objects.toString(value));
        return terminalStatus;
    }

    public static TerminalStatus parseOil(AttachInfo attachInfo, TerminalStatus terminalStatus) {
        int upload = BitOperator.byteToInteger(attachInfo.getInfoData());
        int type = upload & OIL_TYPE_MASK;
        String plainString = BigDecimal.valueOf(upload & OIL_MASK)
                .divide(BigDecimal.TEN, SCALE_1, RoundingMode.HALF_UP)
                .toPlainString();
        if (OilType.isPercent(type)) {
            terminalStatus.getExDataMap().put(LocationEumDef.Ext_Oil_Percent, plainString);
        } else {
            terminalStatus.getExDataMap().put(LocationEumDef.Ext_Oil_Volum, plainString);
        }
        return terminalStatus;
    }

    public static TerminalStatus parseEngineCoolantTemperature(AttachInfo attachInfo, TerminalStatus terminalStatus) {
        int value = BitOperator.byteToInteger(attachInfo.getInfoData()) + TEMPERATURE_OFFSET;
        terminalStatus.getExDataMap().put(LocationEumDef.EXT_ECT, Objects.toString(value));
        return terminalStatus;
    }

    public static TerminalStatus parseIntakeAirTemperature(AttachInfo attachInfo, TerminalStatus terminalStatus) {
        int value = BitOperator.byteToInteger(attachInfo.getInfoData()) + TEMPERATURE_OFFSET;
        terminalStatus.getExDataMap().put(LocationEumDef.EXT_IAT, Objects.toString(value));
        return terminalStatus;
    }

    public static TerminalStatus parseManifoldAbsolutePressure(AttachInfo attachInfo, TerminalStatus terminalStatus) {
        int value = BitOperator.byteToInteger(attachInfo.getInfoData());
        terminalStatus.getExDataMap().put(LocationEumDef.EXT_MAP, Objects.toString(value));
        return terminalStatus;
    }

    public static TerminalStatus parseFuelPressure(AttachInfo attachInfo, TerminalStatus terminalStatus) {
        int value = BitOperator.byteToInteger(attachInfo.getInfoData());
        terminalStatus.getExDataMap().put(LocationEumDef.EXT_FUEL_PRESSURE, Objects.toString(value));
        return terminalStatus;
    }

    public static TerminalStatus parseThrottlePositioner(AttachInfo attachInfo, TerminalStatus terminalStatus) {
        int value = BitOperator.byteToInteger(attachInfo.getInfoData());
        terminalStatus.getExDataMap().put(LocationEumDef.EXT_TP, Objects.toString(value));
        return terminalStatus;
    }

    public static TerminalStatus parseFuelUsageRate(AttachInfo attachInfo, TerminalStatus terminalStatus) {
        String plainString = BigDecimal.valueOf(BitOperator.byteToInteger(attachInfo.getInfoData()))
                .divide(BigDecimal.TEN, SCALE_2, RoundingMode.HALF_UP)
                .toPlainString();
        terminalStatus.getExDataMap().put(LocationEumDef.EXT_FUEL_USAGE_RATE, plainString);
        return terminalStatus;
    }

    public static TerminalStatus parseAirFlow(AttachInfo attachInfo, TerminalStatus terminalStatus) {
        String plainString = BigDecimal.valueOf(BitOperator.byteToInteger(attachInfo.getInfoData()))
                .divide(BigDecimal.TEN, SCALE_1, RoundingMode.HALF_UP)
                .toPlainString();
        terminalStatus.getExDataMap().put(LocationEumDef.EXT_AIR_FLOW, plainString);
        return terminalStatus;
    }

    public static TerminalStatus parseVin(AttachInfo attachInfo, TerminalStatus terminalStatus) {
        byte[] infoData = attachInfo.getInfoData();
        terminalStatus.getExDataMap().put(LocationEumDef.EXT_VIN, StrUtil.str(infoData, StandardCharsets.UTF_8));
        return terminalStatus;
    }

    public static TerminalStatus parseRealtimeEngineLoad(AttachInfo attachInfo, TerminalStatus terminalStatus) {
        int value = BitOperator.byteToInteger(attachInfo.getInfoData());
        terminalStatus.getExDataMap().put(LocationEumDef.EXT_REALTIME_ENGINE_LOAD, Objects.toString(value));
        return terminalStatus;
    }

    public static TerminalStatus parseTotalMileage(AttachInfo attachInfo, TerminalStatus terminalStatus) {
        String plainString = BigDecimal.valueOf(BitOperator.byteToInteger(attachInfo.getInfoData()))
                .divide(BigDecimal.TEN, 0, RoundingMode.HALF_UP)
                .multiply(new BigDecimal(1000))
                .toPlainString();
        terminalStatus.getExDataMap().put(LocationEumDef.EXT_GPS_MILEAGE, plainString);
        return terminalStatus;
    }

    public static TerminalStatus parseEnduranceMileage(AttachInfo attachInfo, TerminalStatus terminalStatus) {
        String plainString = BigDecimal.valueOf(BitOperator.byteToInteger(attachInfo.getInfoData()))
                .divide(BigDecimal.TEN, 0, RoundingMode.HALF_UP)
                .multiply(new BigDecimal(1000))
                .toPlainString();
        terminalStatus.getExDataMap().put(LocationEumDef.EXT_ENDURANCE_MILEAGE, plainString);
        return terminalStatus;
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
