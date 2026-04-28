package com.swd.ljdw.protocol.protoConcox.server;

import com.swd.ljdw.protocol.common.channelHandler.command.CommSelectInitializer;
import com.swd.ljdw.protocol.protoConcox.server.commHandler.ConcoxCommSelectHandler;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2022/1/10
 */
@Component
public class ConcoxCommSelectInitializer extends CommSelectInitializer<ConcoxCommSelectHandler> {
    public ConcoxCommSelectInitializer() {
        super(ConcoxCommSelectHandler.class);
    }
}
