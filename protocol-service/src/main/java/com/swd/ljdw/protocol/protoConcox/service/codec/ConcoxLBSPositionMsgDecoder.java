package com.swd.ljdw.protocol.protoConcox.service.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoConcox.common.PackageConstant;
import com.swd.ljdw.protocol.util.HexStringUtils;

import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author LSY
 * @since 2022/1/19
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class ConcoxLBSPositionMsgDecoder extends ByteToMessageDecoder {

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        log.info(">>>>>>>>>[LBS定位],imei={},orgin={}", imei, HexStringUtils.splitHexString(in));
        Channel channel = ctx.channel();
        int bodyStartIndex = channel.attr(PackageConstant.BODY_START_INDEX_ATTR_KEY).get();
        Position position = new Position();
        position.setImei(imei);

        bodyStartIndex = GPSParser.parseDateTime(bodyStartIndex, in, position);
        LBSParser.parseMultiLBS(bodyStartIndex, in, position);

        out.add(position);
        in.skipBytes(in.readableBytes());
    }
}
