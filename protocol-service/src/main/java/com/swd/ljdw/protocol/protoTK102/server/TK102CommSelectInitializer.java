package com.swd.ljdw.protocol.protoTK102.server;

import com.swd.ljdw.protocol.common.channelHandler.command.CommSelectInitializer;
import com.swd.ljdw.protocol.protoTK102.server.commHandler.TK102CommSelectHandler;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2021/11/16
 */
@Component
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class TK102CommSelectInitializer extends CommSelectInitializer<TK102CommSelectHandler> {

    public TK102CommSelectInitializer() {
        super(TK102CommSelectHandler.class);
    }

}
