package com.swd.ljdw.protocol.protoSuntech.service.coder;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoSuntech.common.PackageConstant;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import io.netty.util.ReferenceCountUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2022/5/6
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class SuntechStatusReportZipDecoder extends ByteToMessageDecoder {
    /** MODEL */
    private static final byte MODEL_INDEX_ZIP = PackageConstant.DEV_ID_INDEX_ZIP + PackageConstant.DEV_ID_LENGTH_ZIP;
    private static final byte MODEL_LENGTH_ZIP = 1;
    /** SW_VER */
    private static final byte SW_VER_INDEX_ZIP = MODEL_INDEX_ZIP + MODEL_LENGTH_ZIP;
    private static final byte SW_VER_LENGTH_ZIP = 2;
    /** DATE_TIME */
    private static final byte DATE_TIME_INDEX_ZIP = SW_VER_INDEX_ZIP + SW_VER_LENGTH_ZIP;
    private static final byte DATE_TIME_LENGTH_ZIP = 6;
    /** CELL */
    private static final byte CELL_INDEX_ZIP = DATE_TIME_INDEX_ZIP + DATE_TIME_LENGTH_ZIP;
    private static final byte CELL_LENGTH_ZIP = 3;
    /** LAT */
    private static final byte LAT_INDEX_ZIP = CELL_INDEX_ZIP + CELL_LENGTH_ZIP;
    private static final byte LAT_LENGTH_ZIP = 4;
    private static final byte LAT_INT_LENGTH_ZIP = 1;
    /** LON */
    private static final byte LON_INDEX_ZIP = LAT_INDEX_ZIP + LAT_LENGTH_ZIP;
    private static final byte LON_LENGTH_ZIP = 4;
    private static final byte LON_INT_LENGTH_ZIP = 1;
    /** SPD */
    private static final byte SPD_INDEX_ZIP = LON_INDEX_ZIP + LON_LENGTH_ZIP;
    private static final byte SPD_LENGTH_ZIP = 3;
    private static final byte SPD_INT_LENGTH_ZIP = 2;
    /** CRS */
    private static final byte CRS_INDEX_ZIP = SPD_INDEX_ZIP + SPD_LENGTH_ZIP;
    private static final byte CRS_LENGTH_ZIP = 3;
    private static final byte CRS_INT_LENGTH_ZIP = 2;
    /** SATT_FIX */
    private static final byte SATT_FIX_INDEX_ZIP = CRS_INDEX_ZIP + CRS_LENGTH_ZIP;
    private static final byte SATT_FIX_LENGTH_ZIP = 1;
    private static final short FIX_MASK_ZIP = 0x80;
    private static final short LAT_SIGN_MASK_ZIP = 0x40;
    private static final short LON_SIGN_MASK_ZIP = 0x20;
    /** DIST */
    private static final byte DIST_INDEX_ZIP = SATT_FIX_INDEX_ZIP + SATT_FIX_LENGTH_ZIP;
    private static final byte DIST_LENGTH_ZIP = 4;
    /** PWR_VOLT */
    private static final byte PWR_VOLT_INDEX_ZIP = DIST_INDEX_ZIP + DIST_LENGTH_ZIP;
    private static final byte PWR_VOLT_LENGTH_ZIP = 2;
    private static final byte PWR_VOLT_INT_LENGTH_ZIP = 1;
    /** IO */
    private static final byte IO_INDEX_ZIP = PWR_VOLT_INDEX_ZIP + PWR_VOLT_LENGTH_ZIP;
    private static final byte IO_LENGTH_ZIP = 1;
    /** MODE */
    private static final byte MODE_INDEX_ZIP = IO_INDEX_ZIP + IO_LENGTH_ZIP;
    private static final byte MODE_LENGTH_ZIP = 1;
    /** MSG_NUM */
    private static final byte MSG_NUM_INDEX_ZIP = MODE_INDEX_ZIP + MODE_LENGTH_ZIP;
    private static final byte MSG_NUM_LENGTH_ZIP = 2;
    /** H_METER */
    private static final byte H_METER_INDEX_ZIP = MSG_NUM_INDEX_ZIP + MSG_NUM_LENGTH_ZIP;
    private static final byte H_METER_LENGTH_ZIP = 4;
    /** BCK_VOLT */
    private static final byte BCK_VOLT_INDEX_ZIP = H_METER_INDEX_ZIP + H_METER_LENGTH_ZIP;
    private static final byte BCK_VOLT_LENGTH_ZIP = 2;
    /** MSG_TYPE */
    private static final byte MSG_TYPE_INDEX_ZIP = BCK_VOLT_INDEX_ZIP + BCK_VOLT_LENGTH_ZIP;
    private static final byte MSG_TYPE_LENGTH_ZIP = 1;

    /** 年份前缀 */
    private static final int YEAR_OFFSET = 2000;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        String imei = PackageConstant.getImeiZip(in);
        log.info(">>>>>>>>>[状态信息],imei={},origin={}", imei, ByteBufUtil.hexDump(in));
        Position position = new Position();
        position.setImei(imei);

        parseDateTime(in, position);
        parseGps(in, position);
        parseStatus(in, position);

        in.skipBytes(in.readableBytes());
        out.add(position);
    }

    public void parseDateTime(ByteBuf in, Position position) {
        ByteBuf dateTimeByteBuf = null;
        try {
            dateTimeByteBuf = Unpooled.buffer(DATE_TIME_LENGTH_ZIP);
            in.getBytes(DATE_TIME_INDEX_ZIP, dateTimeByteBuf);
            int index = 0;
            int year = YEAR_OFFSET + dateTimeByteBuf.getByte(index++);
            int month = dateTimeByteBuf.getByte(index++);
            int day = dateTimeByteBuf.getByte(index++);
            int hour = dateTimeByteBuf.getByte(index++);
            int min = dateTimeByteBuf.getByte(index++);
            int sec = dateTimeByteBuf.getByte(index);
            LocalDateTime localDateTime = LocalDateTime.of(year, month, day, hour, min, sec);
            position.setPointDt(localDateTime.format(PacketShare.FULL_DATE_TIME_FORMATTER));
            position.setLongTime(localDateTime.plusHours(8L).toInstant(PacketShare.UTC8).toEpochMilli());
        } finally {
            ReferenceCountUtil.release(dateTimeByteBuf);
        }
    }

    public void parseGps(ByteBuf in, Position position) {
        double lon = PackageConstant.getBigDecimalZip(in, LON_INDEX_ZIP, LON_LENGTH_ZIP, LON_INT_LENGTH_ZIP).doubleValue();
        position.setLon((in.getUnsignedByte(SATT_FIX_INDEX_ZIP) & LON_SIGN_MASK_ZIP) != 0 ? -lon : lon);
        double lat = PackageConstant.getBigDecimalZip(in, LAT_INDEX_ZIP, LAT_LENGTH_ZIP, LAT_INT_LENGTH_ZIP).doubleValue();
        position.setLat((in.getUnsignedByte(SATT_FIX_INDEX_ZIP) & LAT_SIGN_MASK_ZIP) != 0 ? -lat : lat);
        position.setSpeed(PackageConstant.getBigDecimalZip(in, SPD_INDEX_ZIP, SPD_LENGTH_ZIP, SPD_INT_LENGTH_ZIP).intValue());
        position.setDir(PackageConstant.getBigDecimalZip(in, CRS_INDEX_ZIP, CRS_LENGTH_ZIP, CRS_INT_LENGTH_ZIP).intValue());
        position.setIsPointed((in.getUnsignedByte(SATT_FIX_INDEX_ZIP) & FIX_MASK_ZIP) != 0);
        position.setPointType(position.getIsPointed() ? LocationEumDef.POINT_TYPE_GPS : LocationEumDef.POINT_TYPE_UNKNOWN);
    }

    private void parseStatus(ByteBuf in, Position position) {
        BigDecimal pwdVolt = PackageConstant.getBigDecimalZip(in, PWR_VOLT_INDEX_ZIP, PWR_VOLT_LENGTH_ZIP, PWR_VOLT_INT_LENGTH_ZIP).multiply(BigDecimal.valueOf(1000L));
        position.getExDataMap().put(LocationEumDef.Ext_Voltage, Objects.toString(pwdVolt.intValue()));
    }
}
