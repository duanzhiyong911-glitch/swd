package com.swd.ljdw.protocol.protoQG.service.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoQG.common.PackageConstant;
import com.swd.ljdw.protocol.util.DateTimeUtil;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * @author LSY
 * @since 2021/12/13
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class QGCompositeLocationMsgDecoder extends ByteToMessageDecoder {
    /** 基站数量 */
    private static final int LBS_COUNT_START_INDEX = PackageConstant.BODY_START_INDEX;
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

    /** 是否需要回复经纬度标识长度 */
    private static final int NEED_REPLY_LAT_LON_LENGTH = 1;

    /** 秒和毫秒转换系数 */
    private static final long SEC_TO_MILL_DIVISOR = 1000L;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        log.info(">>>>>>>>>[复合定位],orgin={}", HexStringUtils.splitHexString(in));
        out.add(parse(ctx,in));
        in.skipBytes(in.readableBytes());
    }

    private Position parse(ChannelHandlerContext ctx, ByteBuf in) {
        Position position = new Position();
        position.setImei(ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get());
        position.setIsPointed(true);
        position.setPointType(LocationEumDef.POINT_TYPE_UNKNOWN);
        int dynamicDataStartIndex = DYNAMIC_DATA_START_INDEX;
        // LBS定位
        dynamicDataStartIndex = DynamicDataUtil.parseMultiDynamicData(in,position,LBS_COUNT_START_INDEX,dynamicDataStartIndex,LbsDataParser::parse);

        // wifi定位
        dynamicDataStartIndex = DynamicDataUtil.parseMultiDynamicData(in,position,WIFI_COUNT_START_INDEX,dynamicDataStartIndex,WifiDataParser::parse);

        // 蓝牙定位
        dynamicDataStartIndex = DynamicDataUtil.parseMultiDynamicData(in,position,BLUETOOTH_COUNT_START_INDEX,dynamicDataStartIndex, BluetoothDataParser::parse);

        // TODO: 是否回复经纬度

        dynamicDataStartIndex = dynamicDataStartIndex + NEED_REPLY_LAT_LON_LENGTH;
        parseDateTime(in, position, dynamicDataStartIndex);
        return position;
    }

    private void parseDateTime(ByteBuf in, Position position, int dynamicDataStartIndex) {
        int second = in.getInt(dynamicDataStartIndex);
        long millSecond = second * SEC_TO_MILL_DIVISOR;
        ZonedDateTime utcDateTime = ZonedDateTime.ofInstant(Instant.ofEpochSecond(second), ZoneOffset.UTC);
        position.setPointDt(DateTimeUtil.getUTCTime(millSecond));
        position.setLongTime(utcDateTime.withZoneSameInstant(PacketShare.UTC8).toInstant().toEpochMilli());
    }
}
