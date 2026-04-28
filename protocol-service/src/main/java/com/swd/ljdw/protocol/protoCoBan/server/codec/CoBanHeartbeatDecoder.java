package com.swd.ljdw.protocol.protoCoBan.server.codec;

import com.swd.ljdw.protocol.protoCoBan.pojo.CoBanHeartbeatMsg;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author ch
 * @since 2024/8/12
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class CoBanHeartbeatDecoder extends MessageToMessageDecoder<String> {
    @Override
    protected void decode(ChannelHandlerContext ctx, String msg, List<Object> out) throws Exception {
        log.info(">>>>>>>[心跳包],imei={}", msg);
        CoBanHeartbeatMsg heartbeatMsg = CoBanHeartbeatMsg.builder().msg("ON").build();
        out.add(heartbeatMsg);
    }

}
