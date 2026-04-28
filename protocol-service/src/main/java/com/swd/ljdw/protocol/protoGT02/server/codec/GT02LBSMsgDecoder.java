package com.swd.ljdw.protocol.protoGT02.server.codec;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.LbsInfo;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoGT02.common.PackageConstant;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author LSY
 * @since 2021/12/17
 */
@Slf4j
@Component
@ChannelHandler.Sharable
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class GT02LBSMsgDecoder extends MessageToMessageDecoder<String> {

    private static final int TIME_INDEX = PackageConstant.BODY_INDEX;
    private static final int MCC_MNC_INDEX = TIME_INDEX + 1;
    private static final int BASE_NUMBER_INDEX = MCC_MNC_INDEX + 1;

    private static final int MCC_START_INDEX = 0;
    private static final int MCC_LENGTH = 3;
    private static final int MCC_END_INDEX = MCC_START_INDEX + MCC_LENGTH;
    private static final int MNC_START_INDEX = MCC_END_INDEX;
    private static final int MNC_LENGTH = 2;
    private static final int MNC_END_INDEX = MNC_START_INDEX + MNC_LENGTH;

    private static final int DYNAMIC_DATA_START_INDEX = BASE_NUMBER_INDEX + 1;

    private static final int BATTERY_TOP_LIMITATION = 3600;
    private static final int BATTERY_PERCENT_TOP_LIMITATION = 100;
    private static final int BATTERY_VOLT_SCALE = 3;
    private static final BigDecimal BATTERY_CONVERSION_BASE = BigDecimal.valueOf(5600);
    private static final BigDecimal BATTERY_CONVERSION_FRACTION = BigDecimal.valueOf(1 << 10);

    @Override
    protected void decode(ChannelHandlerContext ctx, String msg, List<Object> out) throws Exception {
        String imei = ctx.channel().attr(PackageConstant.IMEI_ATTR_KEY).get();
        log.info(">>>>>>>[基站定位信息],imei={},orgin={}",imei, msg);
        String[] in = msg.split(PacketShare.COMMA);
        Position position = new Position();
        position.setImei(imei);
        int dynamicDataIndex = parseLBS(in, position);
        parseBatteryInfo(in[dynamicDataIndex++], position);
        parseFailureInfo(in[dynamicDataIndex++], position);
        parseXSymbol(in[dynamicDataIndex++], position);
        parseDateTime(in[dynamicDataIndex++], in[TIME_INDEX], position);
        StatusParser.parse(in[dynamicDataIndex],position);

        out.add(position);
    }

    /**
     * 解析X标识
     * @param xStr X
     * @param position 定位信息
     */
    private void parseXSymbol(String xStr, Position position) {
        // do nothing
    }

    /**
     * 解析LBS定位
     * @param in 信息
     * @param position 定位信息
     * @return LBS定位信息结束下标
     */
    @SuppressWarnings("AlibabaLowerCamelCaseVariableNaming")
    private int parseLBS(String[] in, Position position) {
        int dynamicDataIndex = DynamicDataUtil.parseMultiDynamicData(in, position, BASE_NUMBER_INDEX, DYNAMIC_DATA_START_INDEX, LBSDataParser::parse);
        LbsInfo lbsInfo = position.getLbsInfo();
        String mccAndMnc = in[MCC_MNC_INDEX];
        lbsInfo.setMcc(Integer.valueOf(mccAndMnc.substring(MCC_START_INDEX, MCC_END_INDEX)));
        lbsInfo.setMnc(Integer.valueOf(mccAndMnc.substring(MNC_START_INDEX,MNC_END_INDEX)));
        position.setPointType(LocationEumDef.POINT_TYPE_CELL);
        return dynamicDataIndex;
    }

    /**
     * 解析失败信息
     * @param failureInfoStr 失败信息
     * @param position 定位信息
     */
    private void parseFailureInfo(String failureInfoStr, Position position) {
        // do nothing
    }

    /**
     * 解析电量信息
     * @param batteryInfoStr 电量信息
     * @param position 定位信息
     */
    private void parseBatteryInfo(String batteryInfoStr, Position position) {
        int oriBattery = BitOperator.byteToInteger(HexStringUtils.hexString2Bytes(batteryInfoStr));
        int mv = BigDecimal.valueOf(oriBattery)
                .divide(BATTERY_CONVERSION_FRACTION, BATTERY_VOLT_SCALE, RoundingMode.HALF_UP)
                .multiply(BATTERY_CONVERSION_BASE)
                .intValue();
        if (mv > BATTERY_TOP_LIMITATION) {
            mv = BATTERY_TOP_LIMITATION;
        }
        int percent = mv * BATTERY_PERCENT_TOP_LIMITATION / BATTERY_TOP_LIMITATION;
        Map<String, String> exDataMap = position.getExDataMap();
        exDataMap.put(LocationEumDef.Ext_Power_Percent, Objects.toString(percent));
        exDataMap.put(LocationEumDef.Ext_Voltage, Objects.toString(mv));
    }

    /**
     * 解析时间按信息
     * @param dateStr 日期
     * @param timeStr 时间
     * @param position 定位信息
     */
    private static void parseDateTime(String dateStr, String timeStr, Position position) {
        String dateTimeStr = dateStr + timeStr;
        LocalDateTime localDateTime = LocalDateTime.parse(dateTimeStr, PackageConstant.DATE_TIME_FORMATTER);
        position.setPointDt(localDateTime.format(PacketShare.FULL_DATE_TIME_FORMATTER));
        position.setLongTime(localDateTime.plusHours(8L).toInstant(PacketShare.UTC8).toEpochMilli());
    }
}
