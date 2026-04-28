package com.swd.ljdw.protocol.protoTK102.service.codec;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.AlarmTypeConstant;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.constant.PositionStatus;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoTK102.common.PackageConstant;
import com.swd.ljdw.protocol.protoTK102.common.enums.*;

import com.swd.ljdw.protocol.util.PositionUtil;
import com.swd.ljdw.protocol.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2021/11/24
 */
@Slf4j
public class GpsDataParser {

    private static final int YEAR_START_INDEX = 0;
    private static final int YEAR_LENGTH = 2;
    private static final int YEAR_END_INDEX = YEAR_START_INDEX + YEAR_LENGTH;

    private static final int MON_START_INDEX = YEAR_END_INDEX;
    private static final int MON_LENGTH = 2;
    private static final int MON_END_INDEX = MON_START_INDEX + MON_LENGTH;

    private static final int DAY_START_INDEX = MON_END_INDEX;
    private static final int DAY_LENGTH = 2;
    private static final int DAY_END_INDEX = DAY_START_INDEX + DAY_LENGTH;

    private static final int IS_VALID_START_INDEX = DAY_END_INDEX;
    private static final int IS_VALID_LENGTH = 1;
    private static final int IS_VALID_END_INDEX = IS_VALID_START_INDEX + IS_VALID_LENGTH;

    private static final int LAT_DEGREE_START_INDEX = IS_VALID_END_INDEX;
    private static final int LAT_DEGREE_LENGTH = 2;
    private static final int LAT_DEGREE_END_INDEX = LAT_DEGREE_START_INDEX + LAT_DEGREE_LENGTH;

    private static final int LAT_POINT_START_INDEX = LAT_DEGREE_END_INDEX;
    private static final int LAT_POINT_LENGTH = 7;
    private static final int LAT_POINT_END_INDEX = LAT_POINT_START_INDEX + LAT_POINT_LENGTH;

    private static final int LAT_SIGN_START_INDEX = LAT_POINT_END_INDEX;
    private static final int LAT_SIGN_LENGTH = 1;
    private static final int LAT_SIGN_END_INDEX = LAT_SIGN_START_INDEX + LAT_SIGN_LENGTH;

    private static final int LON_DEGREE_START_INDEX = LAT_SIGN_END_INDEX;
    private static final int LON_DEGREE_LENGTH = 3;
    private static final int LON_DEGREE_END_INDEX = LON_DEGREE_START_INDEX + LON_DEGREE_LENGTH;

    private static final int LON_POINT_START_INDEX = LON_DEGREE_END_INDEX;
    private static final int LON_POINT_LENGTH = 7;
    private static final int LON_POINT_END_INDEX = LON_POINT_START_INDEX + LON_POINT_LENGTH;

    private static final int LON_SIGN_START_INDEX = LON_POINT_END_INDEX;
    private static final int LON_SIGN_LENGTH = 1;
    private static final int LON_SIGN_END_INDEX = LON_SIGN_START_INDEX + LON_SIGN_LENGTH;

    private static final int SPEED_START_INDEX = LON_SIGN_END_INDEX;
    private static final int SPEED_LENGTH = 5;
    private static final int SPEED_END_INDEX = SPEED_START_INDEX + SPEED_LENGTH;

    private static final int HOUR_START_INDEX = SPEED_END_INDEX;
    private static final int HOUR_LENGTH = 2;
    private static final int HOUR_END_INDEX = HOUR_START_INDEX + HOUR_LENGTH;

    private static final int MIN_START_INDEX = HOUR_END_INDEX;
    private static final int MIN_LENGTH = 2;
    private static final int MIN_END_INDEX = MIN_START_INDEX + MIN_LENGTH;

    private static final int SEC_START_INDEX = MIN_END_INDEX;
    private static final int SEC_LENGTH = 2;
    private static final int SEC_END_INDEX = SEC_START_INDEX + SEC_LENGTH;

    private static final int DIR_START_INDEX = SEC_END_INDEX;
    private static final int DIR_LENGTH = 6;
    private static final int DIR_END_INDEX = DIR_START_INDEX + DIR_LENGTH;

    private static final int DELIMITER_START_INDEX = DIR_END_INDEX;
    private static final int DELIMITER_LENGTH = 1;
    private static final int DELIMITER_END_INDEX = DELIMITER_START_INDEX + DELIMITER_LENGTH;

    private static final int MAIN_POWER_START_INDEX = DELIMITER_END_INDEX;
    private static final int MAIN_POWER_LENGTH = 1;
    private static final int MAIN_POWER_END_INDEX = MAIN_POWER_START_INDEX + MAIN_POWER_LENGTH;

    private static final int ACC_START_INDEX = MAIN_POWER_END_INDEX;
    private static final int ACC_LENGTH = 1;
    private static final int ACC_END_INDEX = ACC_START_INDEX + ACC_LENGTH;

    private static final int MIXER_START_INDEX = ACC_END_INDEX;
    private static final int MIXER_LENGTH = 1;
    private static final int MIXER_END_INDEX = MIXER_START_INDEX + MIXER_LENGTH;

    private static final int WEIGH_START_INDEX = MIXER_END_INDEX;
    private static final int WEIGH_LENGTH = 1;
    private static final int WEIGH_END_INDEX = WEIGH_START_INDEX + WEIGH_LENGTH;

    private static final int FRONT_DOOR_START_INDEX = WEIGH_END_INDEX;
    private static final int FRONT_DOOR_LENGTH = 1;
    private static final int FRONT_DOOR_END_INDEX = FRONT_DOOR_START_INDEX + FRONT_DOOR_LENGTH;

    private static final int CUTOFF_OIL_AND_ELECTRIC_START_INDEX = FRONT_DOOR_END_INDEX;
    private static final int CUTOFF_OIL_AND_ELECTRIC_LENGTH = 1;
    private static final int CUTOFF_OIL_AND_ELECTRIC_END_INDEX = CUTOFF_OIL_AND_ELECTRIC_START_INDEX + CUTOFF_OIL_AND_ELECTRIC_LENGTH;

    private static final int DEFENCE_START_INDEX = CUTOFF_OIL_AND_ELECTRIC_END_INDEX;
    private static final int DEFENCE_LENGTH = 1;
    private static final int DEFENCE_END_INDEX = DEFENCE_START_INDEX + DEFENCE_LENGTH;

    private static final int SHOCK_START_INDEX = DEFENCE_END_INDEX;
    private static final int SHOCK_LENGTH = 1;
    private static final int SHOCK_END_INDEX = SHOCK_START_INDEX + SHOCK_LENGTH;

    private static final int MIL_FLAG_START_INDEX = SHOCK_END_INDEX;
    private static final int MIL_FLAG_LENGTH = 1;
    private static final int MIL_FLAG_END_INDEX = MIL_FLAG_START_INDEX + MIL_FLAG_LENGTH;

    private static final int MIL_START_INDEX = MIL_FLAG_END_INDEX;
    private static final int MIL_LENGTH = 8;
    private static final int MIL_END_INDEX = MIL_START_INDEX + MIL_LENGTH;

    public static Position parse(String imei, String gpsData) {
        String validFlag = StringUtil.getSubStringOrThrow(gpsData,IS_VALID_START_INDEX, IS_VALID_END_INDEX,PackageConstant.DECODE_EXCEPTION);
        if (!GpsDataValidType.isValid(validFlag)) {
            log.info("GPS信息无效，orgin={}", gpsData);
            return null;
        }

        Position position = new Position();
        position.setImei(imei);
        position.setPointType(LocationEumDef.POINT_TYPE_GPS);
        position.setIsPointed(Boolean.TRUE);

        // 日期
        parseDateTime(gpsData, position);
        // 经纬度
        parseLatLon(gpsData, position);
        // 速度
        parseSpeed(gpsData, position);
        // 方向
        parseDir(gpsData, position);
        // IO状态
        parseIOStatus(gpsData, position);
        // 里程
        parseMileage(gpsData,position);

        return position;
    }

    /**
     * 解析里程
     * @param gpsData gps数据
     * @param position 定位信息
     */
    private static void parseMileage(String gpsData, Position position) {
        String milFlagStr = StringUtil.getSubStringOrThrow(gpsData,MIL_FLAG_START_INDEX, MIL_FLAG_END_INDEX,PackageConstant.DECODE_EXCEPTION);
        if (!MileageValidType.isValid(milFlagStr)) {
            return;
        }
        String milStr = StringUtil.getSubStringOrThrow(gpsData,MIL_START_INDEX, MIL_END_INDEX,PackageConstant.DECODE_EXCEPTION);
        position.setSignalMile(Integer.parseInt(milStr, PackageConstant.HEX_RADIX));
    }

    /**
     * 解析方向
     * @param gpsData gps数据
     * @param position 定位信息
     */
    private static void parseDir(String gpsData, Position position) {
        String dirString = StringUtil.getSubStringOrThrow(gpsData,DIR_START_INDEX,DIR_END_INDEX,PackageConstant.DECODE_EXCEPTION);
        position.setDir(Double.valueOf(dirString).intValue());
    }

    /**
     * 解析速度
     * @param gpsData gps数据
     * @param position 定位信息
     */
    private static void parseSpeed(String gpsData, Position position) {
        String speedString = StringUtil.getSubStringOrThrow(gpsData,SPEED_START_INDEX, SPEED_END_INDEX,PackageConstant.DECODE_EXCEPTION);
        position.setSpeed(Double.valueOf(speedString).intValue());
    }

    /**
     * 解析IO状态
     * @param gpsData gps数据
     * @param position 定位信息
     */
    private static void parseIOStatus(String gpsData, Position position) {
        // io status列表
        List<Integer> statusList = new ArrayList<>(8);
        // 主电源状态
        String mainPowerStr = StringUtil.getSubStringOrThrow(gpsData,MAIN_POWER_START_INDEX, MAIN_POWER_END_INDEX,PackageConstant.DECODE_EXCEPTION);
        if (!MainPower.isOpen(mainPowerStr)) {
            statusList.add(PositionStatus.STATUS_SWON);
        }
        // ACC状态
        String accStr = StringUtil.getSubStringOrThrow(gpsData,ACC_START_INDEX, ACC_END_INDEX,PackageConstant.DECODE_EXCEPTION);
        if (AccStatus.isOpen(accStr)) {
            statusList.add(PositionStatus.STATUS_ACCON);
            position.getExDataMap().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Acc_On_Stop.toString());
        } else {
            position.getExDataMap().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Ext_Acc_Off.toString());
        }
        // TODO: mixer状态
        String mixerStr = StringUtil.getSubStringOrThrow(gpsData,MIXER_START_INDEX, MIXER_END_INDEX,PackageConstant.DECODE_EXCEPTION);

        // TODO: 轻重状态
        String weighStr = StringUtil.getSubStringOrThrow(gpsData,WEIGH_START_INDEX, WEIGH_END_INDEX,PackageConstant.DECODE_EXCEPTION);

        // 前门状态
        String frontDoorStr = StringUtil.getSubStringOrThrow(gpsData,FRONT_DOOR_START_INDEX, FRONT_DOOR_END_INDEX,PackageConstant.DECODE_EXCEPTION);
        if (Objects.equals(FrontDoorStatus.get(frontDoorStr), FrontDoorStatus.OPEN)) {
            statusList.add(PositionStatus.STATUS_DOORON);
        }
        // 断油状态
        String cutoffOilStr = StringUtil.getSubStringOrThrow(gpsData,CUTOFF_OIL_AND_ELECTRIC_START_INDEX, CUTOFF_OIL_AND_ELECTRIC_END_INDEX,PackageConstant.DECODE_EXCEPTION);
        if (OilStatus.isCutOff(cutoffOilStr)) {
            statusList.add(PositionStatus.STATUS_OILOFF);
        }
        // 防卫状态
        String defenceStr = StringUtil.getSubStringOrThrow(gpsData,DEFENCE_START_INDEX, DEFENCE_END_INDEX,PackageConstant.DECODE_EXCEPTION);
        statusList.add(DefenceStatus.isDefence(defenceStr) ? PositionStatus.STATUS_LOCK : PositionStatus.STATUS_UNLOCK);
        // 震动状态
        String shockStr = StringUtil.getSubStringOrThrow(gpsData,SHOCK_START_INDEX, SHOCK_END_INDEX,PackageConstant.DECODE_EXCEPTION);
        if (ShockStatus.isShock(shockStr)) {
            Set<Integer> alarmSet = position.getAlarmSet();
            if (CollectionUtils.isEmpty(alarmSet)) {
                alarmSet = new HashSet<>(1);
                position.setAlarmSet(alarmSet);
            }
            alarmSet.add(AlarmTypeConstant.ALARM_TYPE_SHAKING);
        }
        String status = statusList.stream()
                .map(Objects::toString)
                .collect(Collectors.joining(PacketShare.COLON));
        position.setStatus(status);
    }

    /**
     * 解析经纬度
     * @param gpsData gps数据
     * @param position 定位信息
     */
    private static void parseLatLon(String gpsData, Position position) {
        // 纬度
        String latDegreeString = StringUtil.getSubStringOrThrow(gpsData,LAT_DEGREE_START_INDEX, LAT_DEGREE_END_INDEX,PackageConstant.DECODE_EXCEPTION);
        String latPointString = StringUtil.getSubStringOrThrow(gpsData,LAT_POINT_START_INDEX, LAT_POINT_END_INDEX,PackageConstant.DECODE_EXCEPTION);
        String latSignString = StringUtil.getSubStringOrThrow(gpsData,LAT_SIGN_START_INDEX,LAT_SIGN_END_INDEX,PackageConstant.DECODE_EXCEPTION);
        double latValue = PositionUtil.degreeAndPointToDec(latDegreeString, latPointString);
        latValue = GpsDataLatType.isNorth(latSignString) ? latValue : -latValue;
        latValue = new BigDecimal(latValue).setScale(6, RoundingMode.HALF_UP).doubleValue();
        position.setLat(latValue);

        // 经度
        String lonDegreeString = StringUtil.getSubStringOrThrow(gpsData,LON_DEGREE_START_INDEX, LON_DEGREE_END_INDEX,PackageConstant.DECODE_EXCEPTION);
        String lonPointString = StringUtil.getSubStringOrThrow(gpsData,LON_POINT_START_INDEX, LON_POINT_END_INDEX,PackageConstant.DECODE_EXCEPTION);
        String lonSignString = StringUtil.getSubStringOrThrow(gpsData,LON_SIGN_START_INDEX,LON_SIGN_END_INDEX,PackageConstant.DECODE_EXCEPTION);
        double lonValue = PositionUtil.degreeAndPointToDec(lonDegreeString,lonPointString);
        lonValue = GpsDataLonType.isEast(lonSignString) ? lonValue : -lonValue;
        lonValue = new BigDecimal(lonValue).setScale(6, RoundingMode.HALF_UP).doubleValue();
        position.setLon(lonValue);
    }

    /**
     * 解析日期时间
     * @param gpsData gps数据
     * @param position 定位信息
     */
    private static void parseDateTime(String gpsData, Position position) {
        String year = StringUtil.getSubStringOrThrow(gpsData,YEAR_START_INDEX, YEAR_END_INDEX,PackageConstant.DECODE_EXCEPTION);
        String mon = StringUtil.getSubStringOrThrow(gpsData,MON_START_INDEX, MON_END_INDEX,PackageConstant.DECODE_EXCEPTION);
        String day = StringUtil.getSubStringOrThrow(gpsData,DAY_START_INDEX, DAY_END_INDEX,PackageConstant.DECODE_EXCEPTION);
        String hour = StringUtil.getSubStringOrThrow(gpsData,HOUR_START_INDEX, HOUR_END_INDEX,PackageConstant.DECODE_EXCEPTION);
        String min = StringUtil.getSubStringOrThrow(gpsData,MIN_START_INDEX, MIN_END_INDEX,PackageConstant.DECODE_EXCEPTION);
        String sec = StringUtil.getSubStringOrThrow(gpsData,SEC_START_INDEX, SEC_END_INDEX,PackageConstant.DECODE_EXCEPTION);
        LocalDateTime localDateTime = LocalDateTime.parse(year + mon + day + hour + min + sec, PacketShare.DATE_TIME_FORMATTER);
        position.setPointDt(localDateTime.format(PacketShare.FULL_DATE_TIME_FORMATTER));
        position.setLongTime(localDateTime.plusHours(8L).toInstant(PacketShare.UTC8).toEpochMilli());
    }
}
