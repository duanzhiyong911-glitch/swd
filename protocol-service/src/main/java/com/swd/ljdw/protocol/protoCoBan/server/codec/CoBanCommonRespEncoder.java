package com.swd.ljdw.protocol.protoCoBan.server.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.protoCoBan.common.PackageConstant;
import com.swd.ljdw.protocol.protoCoBan.pojo.CoBanCommonRespMsg;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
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
public class CoBanCommonRespEncoder extends MessageToMessageEncoder<CoBanCommonRespMsg> {
    @Override
    protected void encode(ChannelHandlerContext ctx, CoBanCommonRespMsg msg, List<Object> out) {
        if (StringUtils.isEmpty(msg)) {
            return;
        }
        String resp = msg.getMsg();
        ByteBuf respMsgByteBuf = null;
        if (msg.isCommonResp()) {
            String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
            StringJoiner respPack = new StringJoiner(",");
            resp = respPack.add(PackageConstant.RESP_PREFIX)
                    .add("imei:" + imei)
                    .add(msg.getMsg() + ";").toString();
            respMsgByteBuf = Unpooled.wrappedBuffer(resp.getBytes());

        } else {
            respMsgByteBuf = Unpooled.wrappedBuffer(msg.getMsg().getBytes());
        }
        log.info("<<<<<<<[响应resp]resp={}", resp);
        out.add(respMsgByteBuf);
    }


}
