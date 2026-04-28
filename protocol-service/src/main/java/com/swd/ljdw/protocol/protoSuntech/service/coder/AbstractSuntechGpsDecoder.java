package com.swd.ljdw.protocol.protoSuntech.service.coder;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.AlarmTypeConstant;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.constant.PositionStatus;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoSuntech.common.PackageConstant;

import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2022/5/6
 */
@Slf4j
public abstract class AbstractSuntechGpsDecoder extends MessageToMessageDecoder<String> {
    protected static final int DEV_ID_INDEX = PackageConstant.HDR_INDEX + 1;
    protected static final int MODEL_INDEX = DEV_ID_INDEX + 1;
    protected static final int SW_VER_INDEX = MODEL_INDEX + 1;
    protected static final int DATE_INDEX = SW_VER_INDEX + 1;
    protected static final int TIME_INDEX = DATE_INDEX + 1;
    protected static final int CELL_INDEX = TIME_INDEX + 1;
    protected static final int LAT_INDEX = CELL_INDEX + 1;
    protected static final int LON_INDEX = LAT_INDEX + 1;
    protected static final int SPD_INDEX = LON_INDEX + 1;
    protected static final int CRS_INDEX = SPD_INDEX + 1;
    protected static final int SATT_INDEX = CRS_INDEX + 1;
    protected static final int FIX_INDEX = SATT_INDEX + 1;
    protected static final int DIST_INDEX = FIX_INDEX + 1;
    protected static final int PWR_VOLT_INDEX = DIST_INDEX + 1;
    protected static final int IO_INDEX = PWR_VOLT_INDEX + 1;

    private static final String IS_POINTED = "1";
    private static final int ACC_INDEX = 0;
    private static final char ACC_ON = '1';
    private static final int INPUT_1 = ACC_INDEX + 1;
    private static final int INPUT_2 = INPUT_1 + 1;
    private static final int INPUT_3 = INPUT_2 + 1;
    private static final char INPUT_OPEN = '0';
    private static final int OUTPUT_1 = INPUT_3 + 1;
    private static final int OUTPUT_2 = OUTPUT_1 + 1;
    private static final char OUTPUT_ACTIVE = '1';

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHH:mm:ss");

    @Override
    protected void decode(ChannelHandlerContext ctx, String msg, List<Object> out) throws Exception {
        String[] split = PackageConstant.splitStrMsg(msg);
        String imei = PackageConstant.deviceIdToImei(split[DEV_ID_INDEX]);
        log.info(">>>>>>>>>[状态信息],imei={},origin={}", imei, msg);
        Position position = new Position();
        position.setImei(imei);

        parseDateTime(split, position);
        parseGps(split, position);
        parseStatus(split, position);
        parse(split, position);

        out.add(position);
    }

    private void parseDateTime(String[] split, Position position) {
        LocalDateTime localDateTime = LocalDateTime.parse(split[DATE_INDEX] + split[TIME_INDEX], DATE_TIME_FORMATTER);
        position.setPointDt(localDateTime.format(PacketShare.FULL_DATE_TIME_FORMATTER));
        position.setLongTime(localDateTime.plusHours(8L).toInstant(PacketShare.UTC8).toEpochMilli());
    }

    private void parseGps(String[] split, Position position) {
        position.setLon(Double.parseDouble(split[LON_INDEX]));
        position.setLat(Double.parseDouble(split[LAT_INDEX]));
        position.setSpeed(Double.valueOf(split[SPD_INDEX]).intValue());
        position.setDir(Double.valueOf(split[CRS_INDEX]).intValue());
        position.setIsPointed(Objects.equals(split[FIX_INDEX], IS_POINTED));
        position.setPointType(position.getIsPointed() ? LocationEumDef.POINT_TYPE_GPS : LocationEumDef.POINT_TYPE_UNKNOWN);
    }

    private void parseStatus(String[] split, Position position) {
        parseIOStatus(split, position);
        parseVoltage(split, position);
    }

    /**
     * 解析IO状态
     * @param split 信息
     * @param position 定位消息
     */
    private void parseIOStatus(String[] split, Position position) {
        String ioStatus = split[IO_INDEX];
        parseAcc(ioStatus, position);
        parseSOS(ioStatus, position);
        parseCutOff(ioStatus, position);
    }

    /**
     * 解析Acc状态
     * @param ioStatus IO状态
     * @param position 定位消息
     */
    private void parseAcc(String ioStatus, Position position) {
        if (ioStatus.charAt(ACC_INDEX) == ACC_ON) {
            position.addStatus(Objects.toString(PositionStatus.STATUS_ACCON));
            position.getExDataMap().put(LocationEumDef.Ext_Acc_Status, Objects.toString(LocationEumDef.Acc_On_Stop));
        } else {
            position.getExDataMap().put(LocationEumDef.Ext_Acc_Status, Objects.toString(LocationEumDef.Ext_Acc_Off));
        }
    }

    /**
     * 解析SOS告警
     * @param ioStatus IO状态
     * @param position 定位消息
     */
    private void parseSOS(String ioStatus, Position position) {
        if (ioStatus.charAt(INPUT_2) != INPUT_OPEN) {
            position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SOS);
        }
    }

    /**
     * 解析断油电状态
     * @param ioStatus IO状态
     * @param position 定位消息
     */
    private void parseCutOff(String ioStatus, Position position) {
        if (ioStatus.charAt(OUTPUT_1) == OUTPUT_ACTIVE) {
            position.addStatus(Objects.toString(PositionStatus.STATUS_CUT_OFF));
            position.getExDataMap().put(LocationEumDef.EXT_OIL_ELECTRICITY_STATUS, LocationEumDef.EXT_OIL_ELECTRICITY_OFF);
        }
    }

    /**
     * 解析外接电源电压
     * @param split 信息
     * @param position 定位消息
     */
    private void parseVoltage(String[] split, Position position) {
        position.getExDataMap().put(LocationEumDef.Ext_Voltage,Objects.toString((int) (Double.parseDouble(split[PWR_VOLT_INDEX]) * 1000L)));
    }

    /**
     * 解析非公共部分（I/O与H_METER之间的部分）
     *
     * @param split 信息
     * @param position 定位
     */
    protected abstract void parse(String[] split, Position position);
}
