package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.protoJT794.common.EscapeUtil;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import lombok.extern.slf4j.Slf4j;

/**
 * @author LSY
 * @since 2022/9/20
 */
@Slf4j
public class EscapeEncoder extends MessageToByteEncoder<ByteBuf> {
    @Override
    protected void encode(ChannelHandlerContext ctx, ByteBuf msg, ByteBuf out) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        byte[] bytes = EscapeUtil.doEscape4Send(ByteBufUtil.getBytes(msg), PackageConstant.START_SYMBOL_LENGTH, msg.readableBytes() - PackageConstant.END_SYMBOL_LENGTH - 1);
        log.info("imei={},sendToMachine:{}", imei, HexStringUtils.splitHexString(bytes));
        out.writeBytes(bytes);
    }
}
