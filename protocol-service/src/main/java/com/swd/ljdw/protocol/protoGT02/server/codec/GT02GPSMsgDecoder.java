package com.swd.ljdw.protocol.protoGT02.server.codec;

import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoGT02.common.PackageConstant;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * @author LSY
 * @since 2021/12/17
 */
@Slf4j
@Component
@ChannelHandler.Sharable
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class GT02GPSMsgDecoder extends MessageToMessageDecoder<String> {

    private static final int GPS_DATA_START_INDEX = PackageConstant.BODY_INDEX;
    private static final int GPS_DATA_END_INDEX = GPS_DATA_START_INDEX + PackageConstant.GPS_DATA_LENGTH;

    @Override
    protected void decode(ChannelHandlerContext ctx, String msg, List<Object> out) throws Exception {
        String imei = ctx.channel().attr(PackageConstant.IMEI_ATTR_KEY).get();
        log.info(">>>>>>>[定位信息],imei={},orgin={}",imei, msg);
        String[] split = msg.split(PacketShare.COMMA);
        Position position = GPSDataParser.parse(ctx, Arrays.copyOfRange(split, GPS_DATA_START_INDEX, GPS_DATA_END_INDEX));
        out.add(position);
    }
}
