package com.swd.ljdw.protocol.protoGB32960.server;

import com.swd.ljdw.protocol.common.channelHandler.command.CommSelectInitializer;
import com.swd.ljdw.protocol.protoGB32960.server.handler.GB32960CommSelectHandler;
import org.springframework.stereotype.Component;

/**
 * GB32960协议通道初始化器
 *
 * @author ch
 * @since 2025/9/10
 */
@Component
public class GB32960ChannelInitializer extends CommSelectInitializer<GB32960CommSelectHandler> {

    public GB32960ChannelInitializer() {
        super(GB32960CommSelectHandler.class);
    }

}
