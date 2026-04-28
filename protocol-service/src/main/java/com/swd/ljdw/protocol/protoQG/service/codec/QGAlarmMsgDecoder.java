package com.swd.ljdw.protocol.protoQG.service.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.TerminalStatus;
import com.swd.ljdw.protocol.protoQG.common.PackageConstant;
import com.swd.ljdw.protocol.util.DateTimeUtil;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2021/12/13
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class QGAlarmMsgDecoder extends ByteToMessageDecoder {
    /** 电量百分比 */
    private static final int POWER_PERCENT_START_INDEX = PackageConstant.BODY_START_INDEX;
    private static final int POWER_PERCENT_LENGTH = 1;
    private static final int POWER_PERCENT_END_INDEX = POWER_PERCENT_START_INDEX + POWER_PERCENT_LENGTH;
    /** 卫星数量 */
    private static final int GPS_COUNT_START_INDEX = POWER_PERCENT_END_INDEX;
    private static final int GPS_COUNT_LENGTH = 1;
    private static final int GPS_COUNT_END_INDEX = GPS_COUNT_START_INDEX + GPS_COUNT_LENGTH;
    /** SIM卡信号 */
    private static final int SIM_SIGNAL_START_INDEX = GPS_COUNT_END_INDEX;
    private static final int SIM_SIGNAL_LENGTH = 1;
    private static final int SIM_SIGNAL_END_INDEX = SIM_SIGNAL_START_INDEX + SIM_SIGNAL_LENGTH;
    /** 报警时间 */
    private static final int ALARM_TIME_START_INDEX = SIM_SIGNAL_END_INDEX;
    private static final int ALARM_TIME_LENGTH = 4;
    private static final int ALARM_TIME_END_INDEX = ALARM_TIME_START_INDEX + ALARM_TIME_LENGTH;
    /** 报警内容 */
    private static final int ALARM_DATA_START_INDEX = ALARM_TIME_END_INDEX;

    private static final String KEY_VALUE_DELIMITER = "=";

    /** 秒和毫秒转换系数 */
    private static final long SEC_TO_MILL_DIVISOR = 1000L;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        log.info(">>>>>>>>>[上报告警],orgin={}", HexStringUtils.splitHexString(in));
        out.add(parse(ctx,in));
        in.skipBytes(in.readableBytes());
    }

    private Object parse(ChannelHandlerContext ctx, ByteBuf in) {
        Position position = new Position();
        position.setImei(ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get());

        ByteBuf alarmBuffer = Unpooled.buffer(in.readableBytes() - ALARM_DATA_START_INDEX);
        in.getBytes(ALARM_DATA_START_INDEX,alarmBuffer);
        String alarmDataStr = alarmBuffer.toString(StandardCharsets.US_ASCII);
        String[] keyValueArr = alarmDataStr.split(PacketShare.COMMA);
        for (String keyValue : keyValueArr) {
            String[] keyAndValue = keyValue.split(PacketShare.EQUAL_SIGN);
            KeyValueParser.parse(keyAndValue, position);
        }

        // 电量百分比
        position.getExDataMap().put(LocationEumDef.Ext_Power_Percent, String.valueOf(in.getByte(POWER_PERCENT_START_INDEX)));

        if (Objects.nonNull(position.getPointType())) {
            // 报警时间
            int second = in.getInt(ALARM_TIME_START_INDEX);
            long millSecond = second * SEC_TO_MILL_DIVISOR;
            ZonedDateTime utcDateTime = ZonedDateTime.ofInstant(Instant.ofEpochSecond(second), ZoneOffset.UTC);
            position.setPointDt(DateTimeUtil.getUTCTime(millSecond));
            position.setLongTime(utcDateTime.withZoneSameInstant(PacketShare.UTC8).toInstant().toEpochMilli());
            return position;
        }

        // 没有经纬度则返回状态信息
        TerminalStatus terminalStatus = new TerminalStatus();
        BeanUtils.copyProperties(position, terminalStatus);
        return terminalStatus;
    }
}
