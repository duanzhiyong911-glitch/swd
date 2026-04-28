package com.swd.ljdw.protocol.protoTeltonika.server;

import com.swd.ljdw.protocol.common.ServerHandlerBase;
import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.util.HexStringUtils;
import com.swd.ljdw.protocol.util.StringUtil;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;


@Slf4j
@Component("sliceServerHandlerTeltonika")
@ChannelHandler.Sharable
public class SliceServerHandler extends ServerHandlerBase {


    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        ByteBuf buf = (ByteBuf) msg;
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        if (StringUtil.isNotEmpty(imei)){
            log.info("设备imei:{}，上传原始报文:{}",imei,HexStringUtils.splitHexString(ByteBufUtil.getBytes(buf)));
        }
        if (buf.readableBytes() == 1 && buf.readUnsignedByte() == 0xff) {
            log.info("设备上传报文：0xFF，不明确用意,暂不做处理");
            return;
        } else {
            ctx.fireChannelRead(msg);
        }
    }


}
