package com.swd.ljdw.protocol.protoIridium.server;

import com.swd.ljdw.protocol.common.channelHandler.command.CommSelectInitializer;
import com.swd.ljdw.protocol.protoIridium.server.handler.IridiumSelectHandler;
import org.springframework.stereotype.Component;


/**
 * @author ch
 */
@Component
public class IridiumSelectInitializer extends CommSelectInitializer<IridiumSelectHandler> {
    public IridiumSelectInitializer() {
        super(IridiumSelectHandler.class);
    }
}
