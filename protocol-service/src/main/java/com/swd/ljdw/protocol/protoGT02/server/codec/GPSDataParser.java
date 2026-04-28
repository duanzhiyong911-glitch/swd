package com.swd.ljdw.protocol.protoGT02.server.codec;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoGT02.common.PackageConstant;
import com.swd.ljdw.protocol.protoGT02.common.enums.GpsDataLatType;
import com.swd.ljdw.protocol.protoGT02.common.enums.GpsDataLonType;
import com.swd.ljdw.protocol.protoGT02.common.enums.GpsDataValidType;
import com.swd.ljdw.protocol.util.PositionUtil;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * @author LSY
 * @since 2021/12/17
 */
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class GPSDataParser {

    private static final int TIME_INDEX = 0;
    private static final int DATA_VALID_INDEX = TIME_INDEX + 1;
    private static final int LAT_INDEX = DATA_VALID_INDEX + 1;
    private static final int LAT_SYMBOL_INDEX = LAT_INDEX + 1;
    private static final int LON_INDEX = LAT_SYMBOL_INDEX + 1;
    private static final int LON_SYMBOL_INDEX = LON_INDEX + 1;
    private static final int SPEED_INDEX = LON_SYMBOL_INDEX + 1;
    private static final int DIRECTION_INDEX = SPEED_INDEX + 1;
    private static final int DATE_INDEX = DIRECTION_INDEX + 1;
    private static final int STATUS_INDEX = DATE_INDEX + 1;

    public static final int SPLIT_OFFSET = 2;

    public static final String CONFIRM_MSG_DATE_STR = "000000";

    public static Position parse(ChannelHandlerContext ctx, String[] msg) {
        Position position = new Position();
        position.setIsPointed(GpsDataValidType.isValid(msg[DATA_VALID_INDEX]));
        position.setImei(ctx.channel().attr(PackageConstant.IMEI_ATTR_KEY).get());
        parseDateTime(msg, position);
        parseLonLat(msg, position);
        position.setSpeed(Double.valueOf(msg[SPEED_INDEX]).intValue());
        position.setDir(Integer.valueOf(msg[DIRECTION_INDEX]));
        StatusParser.parse(msg[STATUS_INDEX],position);
        return position;
    }

    private static void parseLonLat(String[] msg, Position position) {
        position.setPointType(LocationEumDef.POINT_TYPE_GPS);
        double lat = transferLonLat(msg[LAT_INDEX]);
        lat = GpsDataLatType.isNorth(msg[LAT_SYMBOL_INDEX]) ? lat : -lat;
        position.setLat(lat);
        double lon = transferLonLat(msg[LON_INDEX]);
        lon = GpsDataLonType.isEast(msg[LON_SYMBOL_INDEX]) ? lon : -lon;
        position.setLon(lon);
    }

    private static void parseDateTime(String[] msg, Position position) {
        String date = msg[DATE_INDEX];
        if (StringUtils.endsWithIgnoreCase(CONFIRM_MSG_DATE_STR, date)) {
            date = LocalDate.now(ZoneOffset.UTC).format(PackageConstant.DATE_FORMATTER);
        }
        String dateTimeStr = date + msg[TIME_INDEX];
        LocalDateTime localDateTime = LocalDateTime.parse(dateTimeStr, PackageConstant.DATE_TIME_FORMATTER);
        position.setPointDt(localDateTime.format(PacketShare.FULL_DATE_TIME_FORMATTER));
        position.setLongTime(localDateTime.plusHours(8L).toInstant(PacketShare.UTC8).toEpochMilli());
    }

    public static double transferLonLat(String lonOrLat) {
        int indexOfDot = lonOrLat.indexOf(PacketShare.DOT);
        int indexOfSplit = indexOfDot - SPLIT_OFFSET;
        return PositionUtil.degreeAndPointToDec(lonOrLat.substring(0, indexOfSplit),lonOrLat.substring(indexOfSplit));
    }

}
