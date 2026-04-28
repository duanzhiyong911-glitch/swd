package com.swd.ljdw.protocol.protoTK102.service;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.PositionEvent;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoTK102.common.PackageConstant;
import com.swd.ljdw.protocol.protoTK102.common.enums.AlarmCode;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2021/11/24
 */
@Component
@ChannelHandler.Sharable
public class AlarmCommHandler extends AbstractCommHandler<Position> {
    @Override
    protected Object process(ChannelHandlerContext ctx, Position position) {

        ctx.fireUserEventTriggered(new PositionEvent(position));

        Integer[] alarmTypeArr = position.getAlarmSet().toArray(new Integer[1]);
        return PackageConstant.ALARM_RESP + AlarmCode.getAlarmCode(alarmTypeArr[0]);
    }
}
