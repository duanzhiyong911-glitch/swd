package com.swd.ljdw.protocol.protoConcox.service.codec;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.util.BitOperator;
import io.netty.buffer.ByteBuf;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

/**
 * @author LSY
 * @since 2022/1/13
 */
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class GPSParser {

    private static final int GPS_COUNT_LENGTH = 1;
    private static final int LAT_LENGTH = 4;
    private static final int LON_LENGTH = 4;
    private static final int SPEED_LENGTH = 1;
    private static final int DIR_STATUS_LENGTH = 2;


    private static final double LAT_LON_POWER = 1800000d;

    private static final int IS_POINTED_INDEX = 12;
    private static final int IS_POINTED_FLAG = 1;
    private static final int LON_INDEX = 11;
    private static final int LON_EAST_FLAG = 0;
    private static final int LAT_INDEX = 10;
    private static final int LAT_NORTH_FLAG = 1;
    private static final int DIR_MASK = 0b1111111111;

    private static final int YEAR_OFFSET = 2000;

    public static int parseDateTime(int bodyStartIndex, ByteBuf in, Position position) {
        byte yearByte = in.getByte(bodyStartIndex++);
        byte monthByte = in.getByte(bodyStartIndex++);
        byte dayByte = in.getByte(bodyStartIndex++);
        byte hourByte = in.getByte(bodyStartIndex++);
        byte minByte = in.getByte(bodyStartIndex++);
        byte secByte = in.getByte(bodyStartIndex++);
        LocalDateTime dateTime = LocalDateTime.of(YEAR_OFFSET + yearByte, monthByte, dayByte, hourByte, minByte, secByte);
        ZonedDateTime zonedDateTime = dateTime.atZone(ZoneOffset.UTC);
        position.setPointDt(dateTime.format(PacketShare.FULL_DATE_TIME_FORMATTER));
        position.setLongTime(zonedDateTime.withZoneSameInstant(PacketShare.UTC8).toInstant().toEpochMilli());
        return bodyStartIndex;
    }

    public static int parseGPS(int bodyStartIndex, ByteBuf in, Position position) {
        position.setPointType(LocationEumDef.POINT_TYPE_UNKNOWN);
        bodyStartIndex += GPS_COUNT_LENGTH;
        double lat = in.getInt(bodyStartIndex) / LAT_LON_POWER;
        bodyStartIndex += LAT_LENGTH;
        double lon = in.getInt(bodyStartIndex) / LAT_LON_POWER;
        bodyStartIndex += LON_LENGTH;
        position.setSpeed((int) in.getByte(bodyStartIndex));
        bodyStartIndex += SPEED_LENGTH;
        short dirAndStatus = in.getShort(bodyStartIndex);
        if (isPointed(dirAndStatus)) {
            position.setIsPointed(true);
            position.setPointType(LocationEumDef.POINT_TYPE_GPS);
        }
        position.setLon(roundDouble(isEast(dirAndStatus) ? lon : -lon));
        position.setLat(roundDouble(isNorth(dirAndStatus) ? lat : -lat));
        position.setDir(dirAndStatus & DIR_MASK);
        return bodyStartIndex + DIR_STATUS_LENGTH;
    }

    private static double roundDouble(double value) {
        return BigDecimal.valueOf(value).setScale(PacketShare.LON_LAT_SCALE, RoundingMode.HALF_UP).doubleValue();
    }

    private static boolean isPointed(short dirAndStatus) {
        int isPointed = BitOperator.getBitAt(dirAndStatus, IS_POINTED_INDEX);
        return isPointed == IS_POINTED_FLAG;
    }

    private static boolean isEast(short dirAndStatus) {
        int isPointed = BitOperator.getBitAt(dirAndStatus, LON_INDEX);
        return isPointed == LON_EAST_FLAG;
    }

    private static boolean isNorth(short dirAndStatus) {
        int isPointed = BitOperator.getBitAt(dirAndStatus, LAT_INDEX);
        return isPointed == LAT_NORTH_FLAG;
    }

    public static void parseMile(int bodyStartIndex, ByteBuf in, Position position) {
        int mile = in.getInt(bodyStartIndex);
        position.setSignalMile(mile);
    }
}
