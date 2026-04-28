package com.swd.ljdw.protocol.protoHC11.server.handler;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.PositionEvent;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoHC11.common.PackageConstant;
import com.swd.ljdw.protocol.protoHC11.common.PacketUtil;
import com.swd.ljdw.protocol.protoHC11.entity.Hc11CommonRespMsg;
import com.swd.ljdw.protocol.protoHC11.entity.Hc11PositionMsg;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class Hc11BlindSpotHandler extends AbstractCommHandler<Hc11PositionMsg> {
    @Override
    protected Object process(ChannelHandlerContext ctx, Hc11PositionMsg msg) throws Exception {
        Position position = PacketUtil.getPosition(msg);
        log.debug("位置补传信息:{}", JSON.toJSONString(position, true));
        ctx.fireUserEventTriggered(new PositionEvent(position));
        return Hc11CommonRespMsg.builder().msg(PackageConstant.HC11_REPAIR_SEND_MSG_ID).build();
    }
}
