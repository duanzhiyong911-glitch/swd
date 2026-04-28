package com.swd.ljdw.protocol.protoQG.service;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.VoiceEvent;
import com.swd.ljdw.protocol.pojo.Voice;
import com.swd.ljdw.protocol.protoQG.common.PackageConstant;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2021/12/21
 */
@Component
@ChannelHandler.Sharable
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class QGVoiceCommHandler extends AbstractCommHandler<Voice> {
    private static final int BODY_LENGTH = 1;

    @Override
    protected Object process(ChannelHandlerContext ctx, Voice voice) throws Exception {
        ctx.fireUserEventTriggered(new VoiceEvent(voice));
        return Unpooled.buffer(BODY_LENGTH).writeByte(PackageConstant.SUCCESS);
    }
}
