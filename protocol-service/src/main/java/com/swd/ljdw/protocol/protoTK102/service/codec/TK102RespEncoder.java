package com.swd.ljdw.protocol.protoTK102.service.codec;

import com.swd.ljdw.protocol.protoTK102.common.PackageConstant;
import com.swd.ljdw.protocol.protoTK102.service.TrackerIdHandler;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageEncoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * @author LSY
 * @since 2021/11/19
 */
@Slf4j
@Component
@ChannelHandler.Sharable
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class TK102RespEncoder extends MessageToMessageEncoder<String> {
    @Override
    protected void encode(ChannelHandlerContext ctx, String msg, List<Object> out) {
        if (StringUtils.isEmpty(msg)) {
            return;
        }

        String trackerId = ctx.channel().attr(TrackerIdHandler.TRACKER_ID_ATTR_KEY).get();
        String resp = new StringBuilder()
                .append(PackageConstant.START_SYMBOL)
                .append(trackerId)
                .append(msg)
                .append(PackageConstant.END_SYMBOL)
                .toString();
        log.info("返回resp={}",resp);
        out.add(resp);
    }
}
