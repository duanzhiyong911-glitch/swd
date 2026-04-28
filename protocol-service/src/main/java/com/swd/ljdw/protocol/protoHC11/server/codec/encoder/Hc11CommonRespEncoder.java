package com.swd.ljdw.protocol.protoHC11.server.codec.encoder;

import com.swd.ljdw.protocol.protoHC11.common.PackageConstant;
import com.swd.ljdw.protocol.protoHC11.common.PacketUtil;
import com.swd.ljdw.protocol.protoHC11.entity.Hc11CommonRespMsg;
import com.swd.ljdw.protocol.protoHC11.server.codec.decoder.Hc11PacketDecoder;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageEncoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.StringJoiner;

/**
 * @author LSY
 * @since 2021/11/19
 */
@Slf4j
@Component
@ChannelHandler.Sharable
public class Hc11CommonRespEncoder extends MessageToMessageEncoder<Hc11CommonRespMsg> {
    @Override
    protected void encode(ChannelHandlerContext ctx, Hc11CommonRespMsg msg, List<Object> out) {
        if (StringUtils.isEmpty(msg)) {
            return;
        }
        String deviceId = ctx.channel().attr(Hc11PacketDecoder.DEVICE_ID_ATTR_KEY).get();
        StringJoiner respPack = new StringJoiner("*");
        respPack.add(PackageConstant.HC11_FIRM)
                .add(deviceId)
                .add(PacketUtil.Int2FourHexStr(msg.getMsg().length()))
                .add(msg.getMsg());

        String resp = new StringBuilder()
                .append(PackageConstant.STR_START_CODE_EX)
                .append(respPack)
                .append(PackageConstant.STR_END_CODE)
                .toString();
        log.info("<<<<<<<[返回resp]resp={}", resp);
        ByteBufAllocator allocator = ByteBufAllocator.DEFAULT;
        ByteBuf byteBuf = allocator.buffer().writeBytes(resp.getBytes());
        out.add(byteBuf);

    }


}
