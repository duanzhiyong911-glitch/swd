package com.swd.ljdw.protocol.protoHC11.server;

import com.swd.ljdw.protocol.common.channelHandler.command.CommSelectInitializer;
import com.swd.ljdw.protocol.protoHC11.server.handler.Hc11SelectHandler;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2022/8/11
 */
@Component
public class Hc11SelectInitializer extends CommSelectInitializer<Hc11SelectHandler> {
    public Hc11SelectInitializer() {
        super(Hc11SelectHandler.class);
    }
}
