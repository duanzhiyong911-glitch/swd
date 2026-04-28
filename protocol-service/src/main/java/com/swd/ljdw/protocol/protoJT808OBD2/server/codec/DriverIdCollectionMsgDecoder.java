package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.DriverIdCollectionMsg;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 驾驶员身份信息采集消息解码器 0x0702
 * 不解析消息内容，仅记录日志并传递消息对象，后续有需要就在此解析加工即可
 * @author xJh
 * @since 2026/2/2 863000000120400
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class DriverIdCollectionMsgDecoder extends ByteToMessageDecoder {
    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        log.info(">>>>>>>>>[驾驶员身份信息采集],imei={},origin={}", imei, HexStringUtils.splitHexString(in));
        out.add(DriverIdCollectionMsg.DEFAULT);
        in.skipBytes(in.readableBytes());
    }
}
