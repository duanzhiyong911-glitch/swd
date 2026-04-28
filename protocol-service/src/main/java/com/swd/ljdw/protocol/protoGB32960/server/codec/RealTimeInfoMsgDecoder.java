package com.swd.ljdw.protocol.protoGB32960.server.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.protoGB32960.common.PacketUtil;
import com.swd.ljdw.protocol.protoGB32960.entity.RealTimeInfoMsg;
import com.swd.ljdw.protocol.protoGB32960.server.codec.parser.RealTimeInfoParser;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.swd.ljdw.protocol.protoGB32960.common.PackageConstant.DATA_UNIT_ATTR_KEY;

/**
 * 实时信息上报消息解码器
 *
 * @author ch
 * @since 2025/9/11
 */
@Slf4j
@Component
@RequiredArgsConstructor
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class RealTimeInfoMsgDecoder extends ByteToMessageDecoder {

    private final TerminalService terminalService;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        try {
            log.info("开始解析实时信息上报消息:{}", HexStringUtils.splitHexString( in));
            byte[] data = PacketUtil.getMsgBody(in);
            String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();

            // 保存数据单元, 用于后续数据响应回复组包
            ctx.channel().attr(DATA_UNIT_ATTR_KEY).set(Unpooled.wrappedBuffer(data));

            Terminal typeByImei = terminalService.getTypeByImei(imei);
            RealTimeInfoMsg realTimeInfoMsg = RealTimeInfoParser.parse(data,typeByImei);
            out.add(realTimeInfoMsg);
            in.skipBytes(in.readableBytes());
        } catch (Exception e) {
            log.error("解析实时信息上报消息异常", e);
        }
    }
}
