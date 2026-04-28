package com.swd.ljdw.protocol.protoJT808OBD2.server;

import com.swd.ljdw.protocol.common.channelHandler.command.CommSelectInitializer;
import com.swd.ljdw.protocol.protoJT808OBD2.server.commHandler.JT808OBD2CommSelectHandler;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2022/8/11
 */
@Component
public class JT808OBD2CommSelectInitializer extends CommSelectInitializer<JT808OBD2CommSelectHandler> {
    public JT808OBD2CommSelectInitializer() {
        super(JT808OBD2CommSelectHandler.class);
    }
}
