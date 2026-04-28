package com.swd.ljdw.protocol.protoGB32960.server.commHandler;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.protoGB32960.common.PackageConstant;
import com.swd.ljdw.protocol.protoGB32960.entity.VehicleLogoutMsg;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import static com.swd.ljdw.protocol.protoGB32960.common.PackageConstant.DATA_UNIT_ATTR_KEY;
import static com.swd.ljdw.protocol.protoGB32960.common.PackageConstant.RESP_FLAG_ATTR_KEY;

/**
 * 车辆登出命令处理器
 *
 * @author ch
 * @since 2025/9/11
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class VehicleLogoutCommHandler extends AbstractCommHandler<VehicleLogoutMsg> {


    @Override
    protected Object process(ChannelHandlerContext ctx, VehicleLogoutMsg msg) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        log.info("收到车辆登出: imei={}, 采集时间={}", imei, msg);
        // 保存数据单元, 用于后续数据响应回复组包
        ByteBuf data = ctx.channel().attr(DATA_UNIT_ATTR_KEY).get();
        // 数据单元使用完后设置为null
        ctx.channel().attr(DATA_UNIT_ATTR_KEY).set(null);
        // 设置应答标识
        ctx.channel().attr(RESP_FLAG_ATTR_KEY).set(Unpooled.buffer(PackageConstant.RESPONSE_FLAG_LENGTH).writeByte(PackageConstant.RESPONSE_SUCCESS));

        return Unpooled.buffer(data.readableBytes()).writeBytes(data);
    }
}
