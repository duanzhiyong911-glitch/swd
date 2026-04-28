package com.swd.ljdw.protocol.protoSuntech.server;

import com.swd.ljdw.protocol.common.channelHandler.command.CommSelectInitializer;
import com.swd.ljdw.protocol.protoSuntech.server.commHandler.SuntechCommSelectHandler;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2022/5/5
 */
@Component
public class SuntechCommSelectInitializer extends CommSelectInitializer<SuntechCommSelectHandler> {
    public SuntechCommSelectInitializer() {
        super(SuntechCommSelectHandler.class);
    }
}
