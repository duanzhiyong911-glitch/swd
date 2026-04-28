package com.swd.ljdw.protocol.protoQG.service.codec;

import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoQG.common.PackageConstant;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author LSY
 * @since 2021/12/10
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class QGSingleLocationMsgDecoder extends ByteToMessageDecoder {
    /** 定位报文偏移量 */
    private static final int SINGLE_LOCATION_DATA_OFFSET = PackageConstant.BODY_START_INDEX;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        log.info(">>>>>>>>>[单个定位],orgin={}", HexStringUtils.splitHexString(in));
        Position position = new Position();
        SingleLocationDataParser.parsePosition(ctx, in.slice(SINGLE_LOCATION_DATA_OFFSET, in.readableBytes() - SINGLE_LOCATION_DATA_OFFSET), position);
        out.add(position);
        in.skipBytes(in.readableBytes());
    }

}
