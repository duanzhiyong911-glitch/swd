package com.swd.ljdw.protocol.protoGB32960.server.codec;

import com.swd.ljdw.protocol.protoGB32960.common.PacketUtil;
import com.swd.ljdw.protocol.protoGB32960.entity.VehicleLoginMsg;
import com.swd.ljdw.protocol.protoGB32960.server.codec.parser.LoginParser;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.swd.ljdw.protocol.protoGB32960.common.PackageConstant.DATA_UNIT_ATTR_KEY;

/**
 * 车辆登入消息解码器
 *
 * @author ch
 * @since 2025/9/11
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class LoginMsgDecoder extends ByteToMessageDecoder {

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        try {
            String imei = PacketUtil.getImei(in);
            byte[] data = PacketUtil.getMsgBody(in);

            // 保存数据单元, 用于后续数据响应回复组包
            ctx.channel().attr(DATA_UNIT_ATTR_KEY).set(Unpooled.wrappedBuffer(data));

            VehicleLoginMsg vehicleLoginMsg = LoginParser.parse(data, imei);
            out.add(vehicleLoginMsg);
            in.skipBytes(in.readableBytes());
        } catch (Exception e) {
            log.error("解析车辆登入消息异常", e);
        }
    }

}
