package com.swd.ljdw.protocol.protoCoBan.server;

import com.swd.ljdw.protocol.common.channelHandler.command.CommSelectInitializer;
import com.swd.ljdw.protocol.protoCoBan.server.handler.CoBanSelectHandler;
import org.springframework.stereotype.Component;

/**
 * @author ch
 * @since 2024/8/12
 */
@Component
public class CoBanSelectInitalizer extends CommSelectInitializer<CoBanSelectHandler> {

    public CoBanSelectInitalizer() {
        super(CoBanSelectHandler.class);
    }
}
