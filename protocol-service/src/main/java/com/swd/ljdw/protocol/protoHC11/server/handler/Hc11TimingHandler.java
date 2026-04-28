package com.swd.ljdw.protocol.protoHC11.server.handler;


import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.LoginEvent;
import com.swd.ljdw.protocol.protoHC11.common.PackageConstant;
import com.swd.ljdw.protocol.protoHC11.common.PacketUtil;
import com.swd.ljdw.protocol.protoHC11.entity.Hc11CommonRespMsg;
import com.swd.ljdw.protocol.protoHC11.entity.TimingMsg;
import com.swd.ljdw.protocol.util.AttributeUtil;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.StringJoiner;

@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class Hc11TimingHandler extends AbstractCommHandler<TimingMsg> {
    @Override
    protected Object process(ChannelHandlerContext ctx, TimingMsg msg) throws Exception {
        String imei = PacketUtil.deviceIdToImei(msg.getDeviceId());
        try {
            ctx.fireUserEventTriggered(new LoginEvent(imei, AttributeUtil.getProtocolName(ctx)));

            StringJoiner stringJoiner = new StringJoiner(",");
            stringJoiner.add(PackageConstant.HC11_TIMING_RESP_MSG_ID)
                    .add("0").add("0").add("0");
            return Hc11CommonRespMsg.builder().msg(stringJoiner.toString()).build();
        } catch (Exception e) {
            log.error("登录失败！", e);
        }
        return null;
    }
}
