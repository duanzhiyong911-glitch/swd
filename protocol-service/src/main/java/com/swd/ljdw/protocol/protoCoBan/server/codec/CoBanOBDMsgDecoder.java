package com.swd.ljdw.protocol.protoCoBan.server.codec;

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
public class CoBanOBDMsgDecoder extends MessageToMessageDecoder<String> {
    @Override
    protected void decode(ChannelHandlerContext ctx, String msg, List<Object> out) throws Exception {
        String result = msg.replaceFirst("^imei:", "");
        String[] msgBodyArr = result.split(",");
        String imei = msgBodyArr[0];
        log.info(">>>>>>>[OBD位置包],imei={},originalBytes={}", imei, msg);


        out.add(null);
    }

}
