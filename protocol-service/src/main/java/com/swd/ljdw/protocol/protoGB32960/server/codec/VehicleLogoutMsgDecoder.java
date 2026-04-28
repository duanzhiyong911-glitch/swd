package com.swd.ljdw.protocol.protoGB32960.server.codec;

import com.swd.ljdw.protocol.protoGB32960.common.PacketUtil;
import com.swd.ljdw.protocol.protoGB32960.entity.VehicleLogoutMsg;
import com.swd.ljdw.protocol.protoGB32960.server.codec.parser.LogoutMsgDataParser;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.swd.ljdw.protocol.protoGB32960.common.PackageConstant.DATA_UNIT_ATTR_KEY;

/**
 * 车辆登出消息解码器
 *
 * @author ch
 * @since 2025/9/11
 */
@Slf4j
@Component
public class VehicleLogoutMsgDecoder extends ByteToMessageDecoder {

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        try {

            byte[] data = PacketUtil.getMsgBody(in);
            // 保存数据单元, 用于后续数据响应回复组包
            ctx.channel().attr(DATA_UNIT_ATTR_KEY).set(Unpooled.wrappedBuffer(data));

            VehicleLogoutMsg vehicleLogoutMsg = LogoutMsgDataParser.parse(data);
            out.add(vehicleLogoutMsg);
        } catch (Exception e) {
            log.error("解析车辆登出消息异常", e);
        }
    }
}
