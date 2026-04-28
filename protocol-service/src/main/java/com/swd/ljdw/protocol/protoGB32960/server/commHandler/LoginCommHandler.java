package com.swd.ljdw.protocol.protoGB32960.server.commHandler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.LoginEvent;
import com.swd.ljdw.protocol.pojo.TerminalStatus;
import com.swd.ljdw.protocol.protoGB32960.common.PackageConstant;
import com.swd.ljdw.protocol.protoGB32960.entity.VehicleLoginMsg;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.util.AttributeUtil;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import static com.swd.ljdw.protocol.protoGB32960.common.PackageConstant.DATA_UNIT_ATTR_KEY;
import static com.swd.ljdw.protocol.protoGB32960.common.PackageConstant.RESP_FLAG_ATTR_KEY;

/**
 * 车辆登入命令处理器
 *
 * @author ch
 * @since 2025/9/11
 */
@Slf4j
@Component
@RequiredArgsConstructor
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class LoginCommHandler extends AbstractCommHandler<VehicleLoginMsg> {

    private final MQProducer mQProducer;

    @Override
    protected Object process(ChannelHandlerContext ctx, VehicleLoginMsg msg) throws Exception {
        log.info("处理车辆登入消息imei:{},msg:{}", msg.getImei(),msg);
        ctx.fireUserEventTriggered(new LoginEvent(msg.getImei(), AttributeUtil.getProtocolName(ctx)));

        TerminalStatus terminalStatus = new TerminalStatus();
        terminalStatus.setImei(msg.getImei());
        terminalStatus.setIccid(msg.getIccid());
        mQProducer.sendStatusMsg(terminalStatus);

        // 保存数据单元, 用于后续数据响应回复组包
        ByteBuf data = ctx.channel().attr(DATA_UNIT_ATTR_KEY).get();
        // 数据单元使用完后设置为null
        ctx.channel().attr(DATA_UNIT_ATTR_KEY).set(null);
        // 设置应答标识
        ctx.channel().attr(RESP_FLAG_ATTR_KEY).set(Unpooled.buffer(PackageConstant.RESPONSE_FLAG_LENGTH).writeByte(PackageConstant.RESPONSE_SUCCESS));

        return Unpooled.buffer(data.readableBytes()).writeBytes(data);
    }
}
