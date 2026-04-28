package com.swd.ljdw.protocol.protoQG.server;

import com.swd.ljdw.protocol.common.channelHandler.command.CommSelectInitializer;
import com.swd.ljdw.protocol.protoQG.server.commHandler.QGCommSelectHandler;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2021/12/7
 */
@Component
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class QGCommSelectInitializer extends CommSelectInitializer<QGCommSelectHandler> {

    public QGCommSelectInitializer() {
        super(QGCommSelectHandler.class);
    }
}
