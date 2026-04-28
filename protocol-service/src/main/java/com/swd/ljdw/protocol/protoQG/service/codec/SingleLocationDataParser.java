package com.swd.ljdw.protocol.protoQG.service.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.constant.PositionStatus;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoQG.common.enums.AccStatus;
import com.swd.ljdw.protocol.protoQG.common.enums.GpsDataLatType;
import com.swd.ljdw.protocol.protoQG.common.enums.GpsDataLonType;
import com.swd.ljdw.protocol.protoQG.common.enums.PointedStatus;
import com.swd.ljdw.protocol.util.DateTimeUtil;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.*;

/**
 * @author LSY
 * @since 2021/12/13
 */
public class SingleLocationDataParser {
    /** 时间 */
    private static final int DATE_TIME_START_INDEX = 0;
    private static final int DATE_TIME_LENGTH = 4;
    private static final int DATE_TIME_END_INDEX = DATE_TIME_START_INDEX + DATE_TIME_LENGTH;
    /** 纬度 */
    private static final int LAT_START_INDEX = DATE_TIME_END_INDEX;
    private static final int LAT_LENGTH = 8;
    private static final int LAT_END_INDEX = LAT_START_INDEX + LAT_LENGTH;
    /** 经度 */
    private static final int LON_START_INDEX = LAT_END_INDEX;
    private static final int LON_LENGTH = 8;
    private static final int LON_END_INDEX = LON_START_INDEX + LON_LENGTH;
    /** 海拔 */
    private static final int ALTITUDE_START_INDEX = LON_END_INDEX;
    private static final int ALTITUDE_LENGTH = 2;
    private static final int ALTITUDE_END_INDEX = ALTITUDE_START_INDEX + ALTITUDE_LENGTH;
    /** 卫星数量 */
    private static final int GPS_COUNT_START_INDEX = ALTITUDE_END_INDEX;
    private static final int GPS_COUNT_LENGTH = 1;
    private static final int GPS_COUNT_END_INDEX = GPS_COUNT_START_INDEX + GPS_COUNT_LENGTH;
    /** 速度 */
    private static final int SPEED_START_INDEX = GPS_COUNT_END_INDEX;
    private static final int SPEED_LENGTH = 1;
    private static final int SPEED_END_INDEX = SPEED_START_INDEX + SPEED_LENGTH;
    /** 航向、状态 */
    private static final int DIR_STATUS_START_INDEX = SPEED_END_INDEX;
    private static final int DIR_STATUS_LENGTH = 2;
    private static final int DIR_STATUS_END_INDEX = DIR_STATUS_START_INDEX + DIR_STATUS_LENGTH;
    /** 模式 */
    private static final int MODE_START_INDEX = DIR_STATUS_END_INDEX;
    private static final int MODE_LENGTH = 1;
    private static final int MODE_END_INDEX = MODE_START_INDEX + MODE_LENGTH;
    /** 上报类型 */
    private static final int UPLOAD_TYPE_START_INDEX = MODE_END_INDEX;
    private static final int UPLOAD_TYPE_LENGTH = 1;
    private static final int UPLOAD_TYPE_END_INDEX = UPLOAD_TYPE_START_INDEX + UPLOAD_TYPE_LENGTH;
    /** 基站数量 */
    private static final int LBS_COUNT_START_INDEX = UPLOAD_TYPE_END_INDEX;
    private static final int LBS_COUNT_LENGTH = 1;
    private static final int LBS_COUNT_END_INDEX = LBS_COUNT_START_INDEX + LBS_COUNT_LENGTH;
    /** wifi数量 */
    private static final int WIFI_COUNT_START_INDEX = LBS_COUNT_END_INDEX;
    private static final int WIFI_COUNT_LENGTH = 1;
    private static final int WIFI_COUNT_END_INDEX = WIFI_COUNT_START_INDEX + WIFI_COUNT_LENGTH;
    /** 蓝牙数量 */
    private static final int BLUETOOTH_COUNT_START_INDEX = WIFI_COUNT_END_INDEX;
    private static final int BLUETOOTH_COUNT_LENGTH = 1;
    private static final int BLUETOOTH_COUNT_END_INDEX = BLUETOOTH_COUNT_START_INDEX + BLUETOOTH_COUNT_LENGTH;

    /** 动态数据：基站数据、wifi数据、蓝牙数据 */
    private static final int DYNAMIC_DATA_START_INDEX = BLUETOOTH_COUNT_END_INDEX;

    /** 秒和毫秒转换系数 */
    private static final long SEC_TO_MILL_DIVISOR = 1000L;
    /** 经纬度转换系数 */
    private static final double LAT_LON_DIVISOR = 1000000D;

    /** ACC状态标识 */
    private static final int ACC_BIT = 11;
    /** GPS定位类型标识 */
    private static final int GPS_TYPE_BIT = ACC_BIT + 1;
    /** GPS定位标识 */
    private static final int GPS_POINTED_BIT = GPS_TYPE_BIT + 1;
    /** 南北纬标识 */
    private static final int LAT_NORTH_SOUTH_BIT = GPS_POINTED_BIT + 1;
    /** 东西经标识 */
    private static final int LON_EAST_WEST_BIT = LAT_NORTH_SOUTH_BIT + 1;
    /** 航向 */
    private static final int DIR_MASK = 0X1FF;

    /** ACC状态变化上报 */
    private static final int ACC_STATUS_CHANGE = 0x03;
    /** 上班打卡 */
    private static final int PUNCH_IN = 0x12;
    /** 下班打卡 */
    private static final int PUNCH_OUT = 0x13;

    /**
     * 解析定位
     * @param ctx 上下文
     * @param in 消息
     * @param position 定位信息
     * @return 处理长度
     */
    public static int parsePosition(ChannelHandlerContext ctx, ByteBuf in, Position position) {
        position.setImei(ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get());
        position.setIsPointed(true);
        parseDateTime(in, position);
        position.setPointType(LocationEumDef.POINT_TYPE_UNKNOWN);

        // gps定位
        parseGps(in, position);

        int dynamicDataStartIndex = DYNAMIC_DATA_START_INDEX;
        // LBS定位
        dynamicDataStartIndex = DynamicDataUtil.parseMultiDynamicData(in, position, LBS_COUNT_START_INDEX, dynamicDataStartIndex, LbsDataParser::parse);

        // wifi定位
        dynamicDataStartIndex = DynamicDataUtil.parseMultiDynamicData(in, position, WIFI_COUNT_START_INDEX, dynamicDataStartIndex, WifiDataParser::parse);

        // 蓝牙定位
        dynamicDataStartIndex = DynamicDataUtil.parseMultiDynamicData(in, position, BLUETOOTH_COUNT_START_INDEX, dynamicDataStartIndex, BluetoothDataParser::parse);

        return dynamicDataStartIndex;
    }

    /**
     * 解析时间
     * @param in 消息
     * @param position 定位信息
     */
    private static void parseDateTime(ByteBuf in, Position position) {
        int second = in.getInt(DATE_TIME_START_INDEX);
        long millSecond = second * SEC_TO_MILL_DIVISOR;
        ZonedDateTime utcDateTime = ZonedDateTime.ofInstant(Instant.ofEpochSecond(second), ZoneOffset.UTC);
        position.setPointDt(DateTimeUtil.getUTCTime(millSecond));
        position.setLongTime(utcDateTime.withZoneSameInstant(PacketShare.UTC8).toInstant().toEpochMilli());
    }

    /**
     * 解析GPS信息
     * @param in 消息
     * @param position 定位信息
     */
    private static void parseGps(ByteBuf in, Position position) {
        short dirOrStatus = in.getShort(DIR_STATUS_START_INDEX);
        // 纬度
        double lat = parseLatOrLon(in, LAT_START_INDEX);
        lat = GpsDataLatType.isNorth(getBit(dirOrStatus, LAT_NORTH_SOUTH_BIT)) ? lat : -lat;
        position.setLat(lat);
        // 经度
        double lon = parseLatOrLon(in, LON_START_INDEX);
        lon = GpsDataLonType.isEast(getBit(dirOrStatus, LON_EAST_WEST_BIT)) ? lon : -lon;
        position.setLon(lon);
        // 海拔
        position.setAltitude((int) in.getShort(ALTITUDE_START_INDEX));
        // 速度
        position.setSpeed((int) in.getByte(SPEED_START_INDEX));
        // 是否已定位
        position.setIsPointed(PointedStatus.isPointed(getBit(dirOrStatus, GPS_POINTED_BIT)));
        if (position.getIsPointed()) {
            position.setPointType(LocationEumDef.POINT_TYPE_GPS);
        }
        // acc状态
        parseAccStatus(in, position, dirOrStatus);
        // 方向
        position.setDir(dirOrStatus & DIR_MASK);
        // 打卡
        parsePunch(in, position);
    }

    /**
     * 解析打卡状态
     * @param in 消息
     * @param position 定位消息
     */
    private static void parsePunch(ByteBuf in, Position position) {
        // 上报类型
        short uploadType = in.getUnsignedByte(UPLOAD_TYPE_START_INDEX);
        // 打卡
        if (uploadType == PUNCH_IN) {
            position.getExDataMap().put(LocationEumDef.Ext_PUNCH_IN_OUT_STATUS, LocationEumDef.Ext_PUNCH_IN);
            position.getExDataMap().put(LocationEumDef.Ext_PUNCH_IN_OUT_TIME, Objects.toString(position.getLongTime()));
        } else if (uploadType == PUNCH_OUT) {
            position.getExDataMap().put(LocationEumDef.Ext_PUNCH_IN_OUT_STATUS, LocationEumDef.Ext_PUNCH_OUT);
            position.getExDataMap().put(LocationEumDef.Ext_PUNCH_IN_OUT_TIME, Objects.toString(position.getLongTime()));
        }
    }

    /**
     * 解析acc状态
     * @param in 消息
     * @param position 定位消息
     * @param dirOrStatus 定位状态
     */
    private static void parseAccStatus(ByteBuf in, Position position, short dirOrStatus) {
        boolean isAccChange = in.getByte(UPLOAD_TYPE_START_INDEX) == ACC_STATUS_CHANGE;
        if (isAccChange) {
            Integer accStatus = LocationEumDef.Ext_Acc_Off;
            if (AccStatus.isOpen(getBit(dirOrStatus, ACC_BIT))) {
                position.addStatus(PositionStatus.STATUS_ACCON.toString());
                accStatus = LocationEumDef.Acc_On_Stop;
            }
            Map<String, String> exDataMap = Optional.of(position)
                    .map(Position::getExDataMap)
                    .orElseGet(HashMap::new);
            exDataMap.put(LocationEumDef.Ext_Acc_Status, accStatus.toString());
            position.setExDataMap(exDataMap);
        }
    }

    /**
     * 解析经度或纬度
     * @param in 消息
     * @param startIndex 开始位置
     * @return 经度或纬度
     */
    private static double parseLatOrLon(ByteBuf in, int startIndex) {
        return in.getLong(startIndex) / LAT_LON_DIVISOR;
    }

    private static Integer getBit(short dirOrStatus, int bit) {
        return dirOrStatus >> bit & 1;
    }
}
