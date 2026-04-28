package com.swd.ljdw.protocol.protoGB32960.server;

import com.swd.ljdw.protocol.common.channelHandler.*;
import com.swd.ljdw.protocol.common.channelHandler.codec.AttrFieldAppendEncoder;
import com.swd.ljdw.protocol.common.channelHandler.codec.ByteBufFieldAppendEncoder;
import com.swd.ljdw.protocol.common.channelHandler.codec.CalFieldAppendEncoder;
import com.swd.ljdw.protocol.common.channelHandler.event.CmdReplyEventHandler;
import com.swd.ljdw.protocol.common.channelHandler.event.LoginEventHandler;
import com.swd.ljdw.protocol.common.channelHandler.event.PositionEventHandler;
import com.swd.ljdw.protocol.common.channelHandler.event.StatusEventHandler;
import com.swd.ljdw.protocol.common.channelHandler.exception.ExceptionHandler;
import com.swd.ljdw.protocol.common.event.CmdReplyEvent;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.protoGB32960.common.PackageConstant;
import com.swd.ljdw.protocol.protoGB32960.server.codec.GB32960CmdEncoder;
import com.swd.ljdw.protocol.protoGB32960.server.codec.GB32960Decoder;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.timeout.IdleStateHandler;
import io.netty.util.ReferenceCountUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * @author ch
 * @since 2025/9/10
 */
@Component
@RequiredArgsConstructor
public class ServerGB32960ChannelInitializer extends ChannelInitializer<SocketChannel> {


    private final SessionHandler sessionHandler;
    private final UpdateStatusHandler updateStatusHandler;
    private final ExceptionHandler exceptionHandler;
    private final LoginEventHandler loginEventHandler;
    private final PositionEventHandler positionEventHandler;
    private final StatusEventHandler statusEventHandler;
    private final GB32960ChannelInitializer commSelectInitializer;
    private final GB32960CmdEncoder cmdEncoder;
    private final CmdReplyEventHandler cmdReplyEventHandler;


    private static final CheckerHandler CHECKER_HANDLER = new BCCCheckerHandler(-1, 0, -1);
    private static final ByteBufAttrHandler MSG_ID_ATTR_HANDLER = new ByteBufAttrHandler(PackageConstant.MSG_ID_INDEX, PackageConstant.MSG_ID_INDEX + PackageConstant.MSG_ID_LENGTH, PackageConstant.MSG_ID_ATTR_KEY);
    private static final ByteBufAttrHandler PHONE_NUM_ATTR_HANDLER = new ByteBufAttrHandler(PackageConstant.UNIQUE_IDENTIFIER_INDEX, PackageConstant.ENCRYPTION_METHOD_INDEX, PackageConstant.PHONE_NUM_ATTR_KEY);
    private static final ByteBufAttrHandler ENCRYPTION_METHOD_ATTR_HANDLER = new ByteBufAttrHandler(PackageConstant.ENCRYPTION_METHOD_INDEX, PackageConstant.DATA_UNIT_LENGTH_INDEX, PackageConstant.ENCRYPTION_METHOD_ATTR_KEY);
    private static final ByteBufAttrHandler DATA_UNIT_LENGTH_ATTR_HANDLER = new ByteBufAttrHandler(PackageConstant.DATA_UNIT_LENGTH_INDEX, PackageConstant.DATA_UNIT_INDEX, PackageConstant.DATA_UNIT_LENGTH_ATTR_KEY);


    private static final AttrFieldAppendEncoder<ByteBuf> MSG_ID_ATTR_APPEND_HANDLER = new AttrFieldAppendEncoder<>(PackageConstant.MSG_ID_ATTR_KEY, ReferenceCountUtil::retain);
    private static final AttrFieldAppendEncoder<ByteBuf> PHONE_NUM_ATTR_APPEND_HANDLER = new AttrFieldAppendEncoder<>(PackageConstant.PHONE_NUM_ATTR_KEY, ReferenceCountUtil::retain);
    private static final AttrFieldAppendEncoder<ByteBuf> RESP_FLAG_ATTR_APPEND_HANDLER = new AttrFieldAppendEncoder<>(PackageConstant.RESP_FLAG_ATTR_KEY, ReferenceCountUtil::retain, true);
    private static final AttrFieldAppendEncoder<ByteBuf> ENCRYPTION_METHOD_ATTR_APPEND_HANDLER = new AttrFieldAppendEncoder<>(PackageConstant.ENCRYPTION_METHOD_ATTR_KEY, ReferenceCountUtil::retain, true);
    private static final AttrFieldAppendEncoder<ByteBuf> DATA_UNIT_LENGTH_APPEND_HANDLER = new AttrFieldAppendEncoder<>(PackageConstant.DATA_UNIT_LENGTH_ATTR_KEY, ReferenceCountUtil::retain, true);
    private static final CalFieldAppendEncoder BCC_FIELD_APPEND_HANDLER = new CalFieldAppendEncoder(false, CalFieldAppendEncoder.CAL_BCC_FIELD);
    private static final ByteBufFieldAppendEncoder START_SYMBOL_APPEND_HANDLER = new ByteBufFieldAppendEncoder(PackageConstant.START_SYMBOL_BYTE_BUF);

    @Override
    protected void initChannel(SocketChannel ch) throws Exception {
        ChannelPipeline pipeline = ch.pipeline();

        pipeline.addLast(new IdleStateHandler(PacketShare.readerIdleTime, PacketShare.writerIdleTime, PacketShare.allIdleTime, TimeUnit.MINUTES));
        pipeline.addLast(sessionHandler);

        // 拆包
        pipeline.addLast(new GB32960Decoder());


        // 校验
        pipeline.addLast(CHECKER_HANDLER);

        pipeline.addLast(MSG_ID_ATTR_HANDLER);
        pipeline.addLast(PHONE_NUM_ATTR_HANDLER);
        pipeline.addLast(ENCRYPTION_METHOD_ATTR_HANDLER);
        pipeline.addLast(DATA_UNIT_LENGTH_ATTR_HANDLER);


        pipeline.addLast(updateStatusHandler);

        // 添加报文属性
        pipeline.addLast(START_SYMBOL_APPEND_HANDLER);
        pipeline.addLast(BCC_FIELD_APPEND_HANDLER);
        pipeline.addLast(MSG_ID_ATTR_APPEND_HANDLER);
        pipeline.addLast(RESP_FLAG_ATTR_APPEND_HANDLER);
        pipeline.addLast(PHONE_NUM_ATTR_APPEND_HANDLER);
        pipeline.addLast(ENCRYPTION_METHOD_ATTR_APPEND_HANDLER);
        pipeline.addLast(DATA_UNIT_LENGTH_APPEND_HANDLER);

        // 报文解析
        pipeline.addLast(commSelectInitializer);

        pipeline.addLast(cmdEncoder);
        // 业务事件处理
        pipeline.addLast(loginEventHandler);
        pipeline.addLast(positionEventHandler);
        pipeline.addLast(statusEventHandler);
        pipeline.addLast(cmdReplyEventHandler);
        // 异常处理
        pipeline.addLast(exceptionHandler);
    }
}
