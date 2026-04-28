package com.swd.ljdw.protocol.protoCoBan.common;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.LbsInfo;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoCoBan.pojo.CoBanCommonPositionMsg;
import com.swd.ljdw.protocol.util.DateTimeUtil;
import com.swd.ljdw.protocol.util.PositionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * @author ch
 * @since 2024/8/12
 */
@Slf4j
@Component
public class PacketUtil {


    /**
     * 解码位置信息
     *
     * @param msgBodyArr
     * @return
     */
    public static CoBanCommonPositionMsg positionCommonMsgDecode(String[] msgBodyArr) {
        CoBanCommonPositionMsg.CoBanCommonPositionMsgBuilder positionMsgBuilder = CoBanCommonPositionMsg.builder();
        // 告警
        String keyword = msgBodyArr[1];
        positionMsgBuilder.keywords(keyword);
        positionMsgBuilder.isCommandReply(false);
        Set<Integer> alarmSet = new HashSet<>();
        Integer keywordAlarm = PackageConstant.KEYWORDS_MAPPING_ALARM.get(keyword);
        if (Objects.nonNull(keywordAlarm)) {
            alarmSet.add(keywordAlarm);
        }
        String altitudeStr = "0";
        if (msgBodyArr.length >= 13 - 1) {
            // 海拔
            altitudeStr = StringUtils.isEmpty(msgBodyArr[13]) ? "0" : msgBodyArr[13];
        }
        String dirStr = "0";
        if (msgBodyArr.length >= 12 - 1) {
            // 方向
            dirStr = StringUtils.isEmpty(msgBodyArr[12]) ? "0" : msgBodyArr[12];
        }


        // 状态
        Set<Integer> statusSet = new HashSet<>();

        // 默认acc 关0 开1
        if (msgBodyArr.length > 14 - 1) {
            statusSet.add(isNumeric(msgBodyArr[14]) ? Integer.valueOf(msgBodyArr[14]) : 0);
        }
        // 时间
        String dateTime = DateTimeUtil.convertToDateTime(msgBodyArr[2]);

        // F表示gps数据有效，L表示无gps信号。在旧版本中，当L时为5逗号，下面的字段为空。它代表新版本中的LBS，LAC代替纬度，Cellid代替经度
        boolean gpsSignal = msgBodyArr[4].equals("F");

        // gps 有效解析经纬度
        if (gpsSignal) {
            positionMsgBuilder.lat(coordinateConvert(msgBodyArr[7]))
                    .latIdentifying(msgBodyArr[8])
                    .lon(coordinateConvert(msgBodyArr[9]))
                    .lonIdentifying(msgBodyArr[10]);
        }

        LbsInfo lbsInfo = new LbsInfo();
        if (!gpsSignal && !StringUtils.isEmpty(msgBodyArr[7]) && !StringUtils.isEmpty(msgBodyArr[9])) {
            lbsInfo.setLac(Integer.parseInt(msgBodyArr[7], 16));
            lbsInfo.setCellId(Integer.parseInt(msgBodyArr[9], 16));
        }

        String speed = "0";
        if (msgBodyArr.length >= 11 - 1) {
            speed = msgBodyArr[11];
        }


        positionMsgBuilder.imei(msgBodyArr[0])
                .dateTime(dateTime)
                .pointed(msgBodyArr[4].equals("F"))
                .speed(speed)
                .dir((int) Math.round(Double.parseDouble(dirStr)))
                .altitude((int) Math.round(Double.parseDouble(altitudeStr)))
                .statusSet(statusSet)
                .lbsInfo(lbsInfo)
                .alarmSet(alarmSet)
                .pointType(gpsSignal ? LocationEumDef.POINT_TYPE_GPS : LocationEumDef.POINT_TYPE_CELL);

        return positionMsgBuilder.build();
    }


    /**
     * 解码位置信息
     *
     * @param msgBodyArr
     * @return
     */
    public static CoBanCommonPositionMsg positionOBDMsgDecode(String[] msgBodyArr) {
        // 告警
        Set<Integer> alarmSet = new HashSet<>();
        Integer keywordAlarm = PackageConstant.KEYWORDS_MAPPING_ALARM.get(msgBodyArr[1]);
        alarmSet.add(keywordAlarm);

        // 状态
        Set<Integer> statusSet = new HashSet<>();

        // 默认acc 关0 开1
        statusSet.add(isNumeric(msgBodyArr[14]) ? Integer.valueOf(msgBodyArr[14]) : 0);

        // 时间
        String dateTime = DateTimeUtil.convertToDateTime(msgBodyArr[2]);

        CoBanCommonPositionMsg positionMsg = CoBanCommonPositionMsg.builder()
                .imei(msgBodyArr[0])
                .dateTime(dateTime)
                .pointed(msgBodyArr[4].equals("F"))
                .lat(Double.valueOf(msgBodyArr[7]))
                .latIdentifying(msgBodyArr[8])
                .lon(Double.valueOf(msgBodyArr[9]))
                .lonIdentifying(msgBodyArr[10])
                .speed(msgBodyArr[11])
                .dir(Integer.valueOf(msgBodyArr[12]))
                .altitude(Integer.valueOf(msgBodyArr[13]))
                .statusSet(statusSet)
                .alarmSet(alarmSet)
                .build();

        positionMsg.setPointType(LocationEumDef.POINT_TYPE_GPS);

        return positionMsg;
    }


    /**
     * 判断是否是数字
     *
     * @param str
     * @return
     */
    public static boolean isNumeric(String str) {
        if (StringUtils.isEmpty(str)) {
            return false;
        }
        for (char c : str.toCharArray()) {
            if (!Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }


    /**
     * CoBanPositionMsg 转 Position
     *
     * @param msg
     * @return
     */
    public static Position getPosition(CoBanCommonPositionMsg msg) {
        Position position = null;
        try {
            position = new Position();
            // PointDt utc时区
            Long dateTime = DateTimeUtil.stringToDateTime(msg.getDateTime()).getTime();
            // LongTime utc+8时区
            LocalDateTime localDateTime = LocalDateTime.parse(msg.getDateTime(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            position.setImei(msg.getImei());
            position.setLongTime(localDateTime.plusHours(8L).toInstant(PacketShare.UTC8).toEpochMilli());
            position.setPointDt(DateTimeUtil.timeStampDate(dateTime));
            position.setLon(msg.getLon());
            position.setLat(msg.getLat());
            position.setDir(msg.getDir());
            position.setPointType(msg.getPointType());
            if (!CollectionUtils.isEmpty(msg.getStatusSet())) {
                position.setStatus(PositionUtil.statusSet2String(msg.getStatusSet()));
            }
            if (!CollectionUtils.isEmpty(msg.getAlarmSet())) {
                position.setAlarmSet(msg.getAlarmSet());
            }
            if (!CollectionUtils.isEmpty(msg.getExDataMap())) {
                position.setExDataMap(msg.getExDataMap());
            }
            if (!StringUtils.isEmpty(msg.getSpeed())) {
                BigDecimal speedBigDecimal = new BigDecimal(msg.getSpeed());
                Integer speedInteger = speedBigDecimal.setScale(0, RoundingMode.DOWN).intValue();
                position.setSpeed(speedInteger);
            }
            position.setAltitude(msg.getAltitude());
            position.setIsPointed(msg.getPointed());
            position.setLbsInfo(msg.getLbsInfo());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return position;
    }


    public static Double coordinateConvert(String coordinate) {
        if (coordinate == null || coordinate.isEmpty()) {
            return 0.0;
        }
        // Find the position of the decimal point
        int decimalIndex = coordinate.indexOf('.');

        // The degrees length is determined by taking two digits before the minutes part
        int degreesLength = decimalIndex - 2;

        // Extract degrees and minutes from the coordinate
        double degrees = Double.parseDouble(coordinate.substring(0, degreesLength));
        double minutes = Double.parseDouble(coordinate.substring(degreesLength));

        // Convert to decimal degrees
        return degrees + (minutes / 60);
    }
}
