package com.swd.ljdw.protocol.protoTianqi.server;

import com.swd.ljdw.protocol.common.channelHandler.command.CommSelectInitializer;
import com.swd.ljdw.protocol.protoTianqi.server.handler.TianqiSelectHandler;
import org.springframework.stereotype.Component;


@Component
public class TianqiSelectInitializer extends CommSelectInitializer<TianqiSelectHandler> {
    public TianqiSelectInitializer() {
        super(TianqiSelectHandler.class);
    }
}
