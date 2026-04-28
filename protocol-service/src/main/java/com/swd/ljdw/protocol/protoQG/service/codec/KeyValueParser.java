package com.swd.ljdw.protocol.protoQG.service.codec;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.AlarmTypeConstant;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.constant.PositionStatus;
import com.swd.ljdw.protocol.pojo.LbsInfo;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.WifiInfo;
import com.swd.ljdw.protocol.protoQG.common.enums.AccStatus;
import com.swd.ljdw.protocol.protoQG.common.enums.GpsDataLatType;
import com.swd.ljdw.protocol.protoQG.common.enums.GpsDataLonType;
import com.swd.ljdw.protocol.protoQG.common.enums.SOSStatus;
import io.netty.util.internal.MacAddressUtil;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.function.BiConsumer;

/**
 * @author LSY
 * @since 2021/12/14
 */
public class KeyValueParser {
    /** 内部电池电量百分比 */
    private static final String LOW_VOLTAGE = "LowVoltage";
    /** 外部电池电量百分比 */
    private static final String LOW_VOLTAGE_EXT = "LowVoltageExt";
    /** 拆卸报警 */
    private static final String UNINSTALL = "Uninstall";
    /** 震动报警 */
    private static final String SHAKE = "Shake";
    /** 围栏报警  */
    private static final String FENCE = "Fence";
    /** ACC 报警 */
    private static final String ACC = "Acc";
    /** 超速报警 */
    private static final String SPEED = "Speed";
    /** SOS 报警 */
    private static final String SOS = "SOS";
    /** 外接电源开关报警 */
    private static final String POWER = "Power";
    /** 报警时经纬度信息 */
    private static final String LNG_LAT = "Lnglat";
    /** 报警时WIFI信息 */
    private static final String WIFI_MAC = "WifiMac";
    /** 报警时LBS信息 */
    private static final String LBS = "Lbs";

    private static final Map<String, BiConsumer<String,Position>> PARSER_MAP = new HashMap<>();

    static {
        PARSER_MAP.put(LOW_VOLTAGE, KeyValueParser::parseLowVoltage);
        PARSER_MAP.put(LOW_VOLTAGE_EXT, KeyValueParser::parseLowVoltageExt);
        PARSER_MAP.put(UNINSTALL, KeyValueParser::parseUninstall);
        PARSER_MAP.put(SHAKE, KeyValueParser::parseShake);
        PARSER_MAP.put(ACC, KeyValueParser::parseAcc);
        PARSER_MAP.put(SPEED, KeyValueParser::parseSpeed);
        PARSER_MAP.put(SOS, KeyValueParser::parseSOS);
        PARSER_MAP.put(LNG_LAT, KeyValueParser::parseGPS);
        PARSER_MAP.put(WIFI_MAC, KeyValueParser::parseWifi);
        PARSER_MAP.put(LBS, KeyValueParser::parseLBS);
    }

    public static void parse(String[] keyAndValue, Position position) {
        Assert.notNull(keyAndValue);
        Assert.notNull(position);
        PARSER_MAP.get(keyAndValue[0]).accept(keyAndValue.length > 1 ? keyAndValue[1] : null,position);
    }

    /**
     * 解析内部电池电量百分比
     * @param value 值
     * @param position 定位信息
     */
    private static void parseLowVoltage(String value, Position position) {
        position.getExDataMap().put(LocationEumDef.Ext_Power_Percent,value);
    }

    /**
     * 解析外部电池电量百分比
     * @param value 值
     * @param position 定位信息
     */
    private static void parseLowVoltageExt(String value, Position position) {
        position.getExDataMap().put(LocationEumDef.Ext_Power_Percent,value);
    }

    /**
     * 解析拆卸报警
     * @param value 值
     * @param position 定位信息
     */
    private static void parseUninstall(String value, Position position) {
        position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_TEAR_DOWN);
    }

    /**
     * 解析震动报警
     * @param value 值
     * @param position 定位信息
     */
    private static void parseShake(String value, Position position) {
        position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SHAKING);
    }

    /**
     * 解析Acc状态
     * @param value 值
     * @param position 定位信息
     */
    private static void parseAcc(String value, Position position) {
        Integer accStatus = LocationEumDef.Ext_Acc_Off;
        if (AccStatus.isOpen(value)) {
            accStatus = LocationEumDef.Acc_On_Stop;
            position.addStatus(PositionStatus.STATUS_ACCON.toString());
        }
        position.getExDataMap().put(LocationEumDef.Ext_Acc_Status, Objects.toString(accStatus));
    }

    /**
     * 解析超速报警
     * @param value 值
     * @param position 定位信息
     */
    private static void parseSpeed(String value, Position position) {
        position.setSpeed(Integer.valueOf(value));
        position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_OVER_SPEED);
    }

    /**
     * 解析SOS报警
     * @param value 值
     * @param position 定位信息
     */
    @SuppressWarnings("AlibabaLowerCamelCaseVariableNaming")
    private static void parseSOS(String value, Position position) {
        if (SOSStatus.isOpen(value)) {
            position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SOS);
        }
    }

    /**
     * 解析报警时GPS定位
     * @param value 值
     * @param position 定位信息
     */
    @SuppressWarnings("AlibabaLowerCamelCaseVariableNaming")
    private static void parseGPS(String value, Position position) {
        String[] split = StringUtils.split(value, PacketShare.VERTICAL_BAR);
        double lon = Double.parseDouble(split[1]);
        lon = GpsDataLonType.isEast(split[0]) ? lon : -lon;
        position.setLon(lon);
        double lat = Double.parseDouble(split[4]);
        lat = GpsDataLatType.isNorth(split[2]) ? lat : -lat;
        position.setLat(lat);
        position.setPointType(LocationEumDef.POINT_TYPE_GPS);
        position.setIsPointed(true);
    }

    /**
     * 解析报警时Wifi定位
     * @param value 值
     * @param position 定位信息
     */
    private static void parseWifi(String value, Position position) {
        String[] wifiStrArr = StringUtils.split(value, PacketShare.VERTICAL_BAR);
        for (String wifiStr : wifiStrArr) {
            String[] macAndSignal = StringUtils.split(wifiStr, PacketShare.COMMA);
            WifiInfo wifiInfo = new WifiInfo();
            wifiInfo.setMac(macAndSignal[0]);
            wifiInfo.setOrgMac(MacAddressUtil.parseMAC(macAndSignal[0]));
            wifiInfo.setSignal(Integer.valueOf(macAndSignal[1]));
            position.getWifiInfoList().add(wifiInfo);
        }
        // 按信号强度排序
        position.getWifiInfoList().sort(Comparator.comparingInt(WifiInfo::getSignal));
        if (!Objects.equals(position.getPointType(), LocationEumDef.POINT_TYPE_GPS)) {
            position.setPointType(LocationEumDef.POINT_TYPE_WIFI);
        }
    }

    /**
     * 解析报警时基站定位
     * @param value 值
     * @param position 定位信息
     */
    @SuppressWarnings("AlibabaLowerCamelCaseVariableNaming")
    private static void parseLBS(String value, Position position) {
        String[] lbsStrArr = StringUtils.split(value, PacketShare.VERTICAL_BAR);
        List<LbsInfo> lbsInfoList = new LinkedList<>();
        for (String lbsStr : lbsStrArr) {
            String[] lbsAndSignal = StringUtils.split(lbsStr, PacketShare.COMMA);
            LbsInfo lbsInfo = new LbsInfo();
            lbsInfo.setMcc(Integer.parseInt(lbsAndSignal[0]));
            lbsInfo.setMnc(Integer.parseInt(lbsAndSignal[1]));
            lbsInfo.setLac(Integer.parseInt(lbsAndSignal[2]));
            lbsInfo.setCellId(Integer.parseInt(lbsAndSignal[3]));
            lbsInfoList.add(lbsInfo);
        }
        // 按信号强度排序
        lbsInfoList.sort(Comparator.comparingInt(LbsInfo::getSignal));
        position.setLbsInfo(lbsInfoList.get(0));
        if (!Objects.equals(position.getPointType(), LocationEumDef.POINT_TYPE_GPS)
                && !Objects.equals(position.getPointType(), LocationEumDef.POINT_TYPE_WIFI)) {
            position.setPointType(LocationEumDef.POINT_TYPE_CELL);
        }
    }
}
