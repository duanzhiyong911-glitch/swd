package com.swd.ljdw.protocol.protoGT02.server;

import com.swd.ljdw.protocol.common.channelHandler.command.CommSelectInitializer;
import com.swd.ljdw.protocol.protoGT02.server.commHandler.GT02CommSelectHandler;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2021/12/15
 */
@Component
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class GT02CommSelectInitializer extends CommSelectInitializer<GT02CommSelectHandler> {

    public GT02CommSelectInitializer() {
        super(GT02CommSelectHandler.class);
    }
}
